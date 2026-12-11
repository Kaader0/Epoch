package com.redabysslucia.dragonrise_reforge.utils;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class GeoBasedParticleUtil {
   private static final Map<String, Map<String, Vec3>> modelBonePivots = new HashMap<>();

   public static void spawnParticlesFromManualPosition(Entity entity, double localX, double localY, double localZ) {
      if (entity.level().isClientSide()) {
         Vec3 pivot = new Vec3(localX, localY, localZ);
         Vec3 worldPos = calculateBoneWorldPosition(entity, pivot);
         spawnParticlesAtPosition(entity, worldPos);
      }
   }

   private static Vec3 calculateBoneWorldPosition(Entity entity, Vec3 pivot) {
      Vec3 entityPos = entity.position();
      double yaw = entity.getYRot() * Math.PI / 180.0;
      double pitch = entity.getXRot() * Math.PI / 180.0;
      double rotatedX = pivot.x() * Math.cos(yaw) - -pivot.z() * Math.sin(yaw);
      double rotatedZ = pivot.x() * Math.sin(yaw) + -pivot.z() * Math.cos(yaw);
      double rotatedY = pivot.y();
      double finalX = rotatedX * Math.cos(pitch) - rotatedY * Math.sin(pitch);
      double finalY = rotatedX * Math.sin(pitch) + rotatedY * Math.cos(pitch);
      double scale = 0.0625;
      Vec3 result = new Vec3(entityPos.x() + finalX * scale, entityPos.y() + finalY * scale, entityPos.z() + rotatedZ * scale);
      System.out.println("Calculated bone position: " + result);
      return result;
   }

   private static void spawnParticlesAtPosition(Entity entity, Vec3 position) {
      System.out.println("Spawning particles at position: " + position);

      for (int i = 0; i < 5; i++) {
         double offsetX = (Math.random() - 0.5) * 0.5;
         double offsetY = (Math.random() - 0.5) * 0.2;
         double offsetZ = (Math.random() - 0.5) * 0.5;
         double velocityX = (Math.random() - 0.2) * 0.2;
         double velocityY = Math.random() * 0.015 + 0.02;
         double velocityZ = (Math.random() - 0.2) * 0.2;
         entity.level()
            .addParticle(ParticleTypes.SMOKE, position.x() + offsetX, position.y() + offsetY, position.z() + offsetZ, velocityX, velocityY, velocityZ);
      }
   }
}
