package com.redabysslucia.dragonrise_reforge.datagen.base;

import com.atsuishio.superbwarfare.data.loot.WreckageLootData;
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Builder;
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry;
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public abstract class SbwWreckageLootProvider implements DataProvider {
   protected final PackOutput output;
   protected final ExistingFileHelper existingFileHelper;
   protected final List<WreckageLootData> lootData = new ArrayList<>();

   public SbwWreckageLootProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
      this.output = output;
      this.existingFileHelper = existingFileHelper;
   }

   public abstract void generate();

   public void add(EntityType<? extends VehicleEntity> type, Builder builder) {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
      if (id != null) {
         this.lootData.add(builder.build(id));
      }
   }

   private JsonObject serialize(WreckageLootData data) {
      JsonObject root = new JsonObject();
      root.addProperty("ID", data.getId().toString());
      JsonArray pools = new JsonArray();

      for (Pool pool : data.getPools()) {
         JsonObject poolObj = new JsonObject();
         JsonArray entries = new JsonArray();

         for (Entry entry : pool.getEntries()) {
            JsonObject entryObj = new JsonObject();
            entryObj.addProperty("Name", entry.getName());
            entryObj.addProperty("Count", entry.getCount());
            entryObj.addProperty("Chance", entry.getChance());
            entries.add(entryObj);
         }

         poolObj.add("Entries", entries);
         poolObj.addProperty("Rolls", pool.getRolls());
         poolObj.addProperty("Source", pool.getSource());
         poolObj.addProperty("Type", pool.getType().name().toLowerCase());
         pools.add(poolObj);
      }

      root.add("Pools", pools);
      return root;
   }

   public CompletableFuture<?> run(CachedOutput pOutput) {
      this.generate();
      List<CompletableFuture<?>> list = new ArrayList<>();
      PathProvider pathProvider = this.output.createPathProvider(Target.DATA_PACK, "sbw/loot");

      for (WreckageLootData data : this.lootData) {
         ResourceLocation id = data.getId();
         if (this.existingFileHelper.exists(id, PackType.SERVER_DATA, ".json", "sbw/loot")) {
            throw new IllegalArgumentException("Duplicate wreckage loot data: " + id);
         }

         Path path = pathProvider.json(id);
         list.add(DataProvider.saveStable(pOutput, this.serialize(data), path));
      }

      return CompletableFuture.allOf(list.toArray(new CompletableFuture[0]));
   }

   public String getName() {
      return "DragonRise Wreckage Loot";
   }
}
