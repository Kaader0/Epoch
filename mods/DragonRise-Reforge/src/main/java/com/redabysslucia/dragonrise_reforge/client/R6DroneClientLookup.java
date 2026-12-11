package com.redabysslucia.dragonrise_reforge.client;

import com.redabysslucia.dragonrise_reforge.entities.special.R6DroneEntity;
import java.util.UUID;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class R6DroneClientLookup {
   private static R6DroneEntity cachedDrone;
   private static String cachedDroneUuid;
   private static long cachedDroneLevelTick = -1L;

   private R6DroneClientLookup() {
   }

   public static R6DroneEntity findDrone(Level level, String uuidString) {
      if (uuidString == null || uuidString.length() != 36) {
         return null;
      } else if (!(level instanceof ClientLevel clientLevel)) {
         return null;
      } else {
         UUID uuid;
         try {
            uuid = UUID.fromString(uuidString);
         } catch (IllegalArgumentException var9) {
            return null;
         }

         if (cachedDrone != null && !cachedDrone.isRemoved() && cachedDrone.level() == level && cachedDroneUuid != null && cachedDroneUuid.equals(uuidString)) {
            return cachedDrone;
         } else {
            long tick = level.getGameTime();
            if (cachedDroneLevelTick == tick && cachedDroneUuid != null && cachedDroneUuid.equals(uuidString)) {
               return cachedDrone;
            } else {
               cachedDroneLevelTick = tick;
               cachedDroneUuid = uuidString;
               cachedDrone = null;

               for (Entity ent : clientLevel.entitiesForRendering()) {
                  if (ent.getUUID().equals(uuid) && ent instanceof R6DroneEntity drone) {
                     cachedDrone = drone;
                     break;
                  }
               }

               return cachedDrone;
            }
         }
      }
   }
}
