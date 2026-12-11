package com.redabysslucia.dragonrise_reforge.entities.utils;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonObject;
import com.redabysslucia.dragonrise_reforge.utils.AirshipInfo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class AirshipVehicle extends VehicleEntity {
   private EngineInfo engineCache;

   public void travel() {
      DefaultVehicleData computed = this.computed();
      if (this.engineCache == null) {
         JsonObject engineInfo = computed.getEngineInfo();

         try {
            this.engineCache = (EngineInfo)DataLoader.GSON.fromJson(engineInfo, AirshipInfo.class);
         } catch (Exception var4) {
            Mod.LOGGER.error("Failed to parse engine info for vehicle {}, {}", this, var4);
         }
      } else {
         this.engineCache.work(this);
      }
   }

   public AirshipVehicle(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public void tick() {
      super.tick();
   }
}
