package com.redabysslucia.dragonrise_reforge.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.redabysslucia.dragonrise_reforge.entities.utils.DirectionArmorRule;
import com.redabysslucia.dragonrise_reforge.entities.utils.VehicleDirectionArmor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "dragonrise_reforge")
public class VehicleDamageModifierLoader extends SimpleJsonResourceReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Gson GSON = new GsonBuilder().setLenient().create();
   private static final String DIRECTORY = "sbw/vehicles";

   public VehicleDamageModifierLoader() {
      super(GSON, "sbw/vehicles");
   }

   protected void apply(Map<ResourceLocation, JsonElement> data, ResourceManager resourceManager, ProfilerFiller profiler) {
      Map<String, List<DirectionArmorRule>> parsed = new HashMap<>();
      int unsupported = 0;

      for (Entry<ResourceLocation, JsonElement> entry : data.entrySet()) {
         JsonElement element = entry.getValue();
         if (element != null && element.isJsonObject()) {
            JsonObject json = element.getAsJsonObject();
            JsonElement modifiers = json.get("DamageModifiers");
            if (modifiers != null && modifiers.isJsonArray()) {
               JsonArray array = modifiers.getAsJsonArray();
               List<DirectionArmorRule> list = new ArrayList<>();

               for (JsonElement modifier : array) {
                  if (modifier.isJsonPrimitive() && modifier.getAsJsonPrimitive().isString()) {
                     String script = modifier.getAsString();
                     if (script.trim().startsWith("$")) {
                        DirectionArmorRule rule = DirectionArmorRule.parse(script);
                        if (rule == null) {
                           unsupported++;
                           LOGGER.warn("不支持的 $ 伤害修正脚本，已忽略：{}（载具 {}）", script, entry.getKey());
                        } else {
                           list.add(rule);
                        }
                     }
                  }
               }

               if (!list.isEmpty()) {
                  parsed.put(entry.getKey().toString(), list);
               }
            }
         }
      }

      VehicleDirectionArmor.setRules(parsed);
      LOGGER.info(
         "载具方向抗性：已加载 {} 辆载具共 {} 条 $ 脚本修正{}",
         new Object[]{VehicleDirectionArmor.vehicleCount(), VehicleDirectionArmor.ruleCount(), unsupported > 0 ? "（另有 " + unsupported + " 条形式不支持，已忽略）" : ""}
      );
   }

   @SubscribeEvent
   public static void onAddReloadListener(AddReloadListenerEvent event) {
      event.addListener(new VehicleDamageModifierLoader());
   }
}
