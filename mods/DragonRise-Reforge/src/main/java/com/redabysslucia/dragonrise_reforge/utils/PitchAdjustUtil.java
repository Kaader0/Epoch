package com.redabysslucia.dragonrise_reforge.utils;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class PitchAdjustUtil {
   public static void adjustedPassengerPitchOnTurret(
      Entity entity, float turretMinPitch, float turretMaxPitch, VehicleEntity vehicle, Float[][] pitchAdjustments
   ) {
      float yaw = vehicle.getTurretYaw(1.0F);
      float r = (Mth.abs(yaw) - 90.0F) / 90.0F;
      float r2;
      if (Mth.abs(yaw) <= 90.0F) {
         r2 = yaw / 90.0F;
      } else if (yaw < 0.0F) {
         r2 = -(180.0F + yaw) / 90.0F;
      } else {
         r2 = (180.0F - yaw) / 90.0F;
      }

      float min = -turretMaxPitch - r * vehicle.getXRot() - r2 * vehicle.getRoll();
      float max = -turretMinPitch - r * vehicle.getXRot() - r2 * vehicle.getRoll();

      for (Float[] adjust : pitchAdjustments) {
         float yawStart = adjust[0];
         float yawEnd = adjust[1];
         float move = adjust[2];
         float minAdjust = adjust[3];
         float maxAdjust = adjust[4];
         if (yaw >= 0.0F) {
            if (yaw >= yawStart && yaw <= yawEnd) {
               min -= minAdjust;
               max += maxAdjust;
            } else if (yaw >= yawStart - move && yaw < yawStart) {
               float factor = Mth.lerp((yawStart - yaw) / move, 1.0F, 0.0F);
               min -= minAdjust * factor;
               max += maxAdjust * factor;
            }
         } else if (yaw <= yawStart && yaw >= yawEnd) {
            min -= minAdjust;
            max += maxAdjust;
         } else if (yaw <= yawStart + move && yaw > yawStart) {
            float factor = Mth.lerp((yawStart - yaw) / -move, 1.0F, 0.0F);
            min -= minAdjust * factor;
            max += maxAdjust * factor;
         }
      }

      float f = Mth.wrapDegrees(entity.getXRot());
      float f1 = Mth.clamp(f, min, max);
      entity.xRotO += f1 - f;
      entity.setXRot(entity.getXRot() + f1 - f);
   }
}
