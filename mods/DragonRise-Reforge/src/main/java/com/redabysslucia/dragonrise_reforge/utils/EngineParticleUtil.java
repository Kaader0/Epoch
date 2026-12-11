package com.redabysslucia.dragonrise_reforge.utils;

import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.OBB.Part;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EngineParticleUtil {
   private static final Map<Entity, Vec3> lastEnginePositions = new HashMap<>();

   public static void spawnMainEngineParticles(Entity entity, Level level) {
      if (level.isClientSide() && entity instanceof OBBEntity obbEntity) {
         for (OBB obb : obbEntity.getOBBs()) {
            if (obb.part == Part.EMPTY) {
               Vec3 obbCenter = OBB.vector3dToVec3(obb.center);
               Vec3 lastPosition = lastEnginePositions.get(entity);
               if (lastPosition == null || lastPosition.distanceToSqr(obbCenter) > 0.01) {
                  spawnSmokeParticlesAtOBB(level, obb);
                  lastEnginePositions.put(entity, obbCenter);
               }
            }
         }
      }
   }

   private static void spawnSmokeParticlesAtOBB(Level level, OBB obb) {
      Vec3 center = OBB.vector3dToVec3(obb.center);

      for (int i = 0; i < 1; i++) {
         double offsetX = (Math.random() - 0.5) * (obb.extents().x * 2.0);
         double offsetY = (Math.random() - 0.5) * (obb.extents().y * 2.0);
         double offsetZ = (Math.random() - 0.5) * (obb.extents().z * 2.0);
         double motionX = (Math.random() - 0.5) * 0.1;
         double motionY = Math.random() * 0.02 + 0.01;
         double motionZ = (Math.random() - 0.5) * 0.1;
         level.addParticle(ParticleTypes.POOF, center.x + offsetX, center.y + offsetY, center.z + offsetZ, motionX, motionY, motionZ);
      }
   }
}
