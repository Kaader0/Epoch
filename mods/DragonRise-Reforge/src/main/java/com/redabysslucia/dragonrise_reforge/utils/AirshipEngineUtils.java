package com.redabysslucia.dragonrise_reforge.utils;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class AirshipEngineUtils {
   public static void airshipEngine(VehicleEntity vehicle, AirshipInfo engineInfo) {
      double buoyancy = engineInfo.getBuoyancy();
      float liftSpeedRate = engineInfo.liftSpeedRate;
      float sinkSpeedRate = engineInfo.sinkSpeedRate;
      float steeringSpeed = engineInfo.steeringSpeed;
      float maxForwardSpeed = engineInfo.maxForwardSpeedRate;
      float maxBackwardSpeed = engineInfo.maxBackwardSpeedRate;
      float powerAdd = engineInfo.getIncrement();
      float powerReduce = engineInfo.getDecrement();
      float dragHorizontal = engineInfo.dragHorizontal;
      float dragVertical = engineInfo.dragVertical;
      int energyCost = (int)(engineInfo.getEnergyCostRate() * Mth.abs((Float)vehicle.getEntityData().get(VehicleEntity.POWER)));
      if (vehicle.getEnergy() < energyCost || vehicle.getMaxEnergy() > 0 && vehicle.getEnergy() <= 0) {
         vehicle.setForwardInputDown(false);
         vehicle.setBackInputDown(false);
         vehicle.setLeftInputDown(false);
         vehicle.setRightInputDown(false);
         vehicle.setUpInputDown(false);
         vehicle.setDownInputDown(false);
         vehicle.getEntityData().set(VehicleEntity.POWER, (Float)vehicle.getEntityData().get(VehicleEntity.POWER) * 0.95F);
         vehicle.getEntityData().set(VehicleEntity.DELTA_ROT, (Float)vehicle.getEntityData().get(VehicleEntity.DELTA_ROT) * 0.5F);
      }

      if (vehicle.getFirstPassenger() == null) {
         vehicle.setLeftInputDown(false);
         vehicle.setRightInputDown(false);
         vehicle.setForwardInputDown(false);
         vehicle.setBackInputDown(false);
         vehicle.setUpInputDown(false);
         vehicle.setDownInputDown(false);
         vehicle.getEntityData().set(VehicleEntity.POWER, 0.0F);
      }

      if (vehicle.forwardInputDown()) {
         vehicle.getEntityData()
            .set(
               VehicleEntity.POWER,
               Math.min(
                  (Float)vehicle.getEntityData().get(VehicleEntity.POWER)
                     + (vehicle.getEntityData().get(VehicleEntity.POWER) < 0.0F ? powerAdd * 2.0F : powerAdd),
                  1.0F
               )
            );
      }

      if (vehicle.backInputDown()) {
         vehicle.getEntityData()
            .set(
               VehicleEntity.POWER,
               org.joml.Math.max(
                  (Float)vehicle.getEntityData().get(VehicleEntity.POWER)
                     - (vehicle.getEntityData().get(VehicleEntity.POWER) > 0.0F ? powerReduce * 2.0F : powerReduce),
                  -1.0F
               )
            );
         if (vehicle.rightInputDown()) {
            vehicle.getEntityData().set(VehicleEntity.DELTA_ROT, (Float)vehicle.getEntityData().get(VehicleEntity.DELTA_ROT) + steeringSpeed);
         } else if (vehicle.leftInputDown()) {
            vehicle.getEntityData().set(VehicleEntity.DELTA_ROT, (Float)vehicle.getEntityData().get(VehicleEntity.DELTA_ROT) - steeringSpeed);
         }
      } else if (vehicle.rightInputDown()) {
         vehicle.getEntityData().set(VehicleEntity.DELTA_ROT, (Float)vehicle.getEntityData().get(VehicleEntity.DELTA_ROT) - steeringSpeed);
      } else if (vehicle.leftInputDown()) {
         vehicle.getEntityData().set(VehicleEntity.DELTA_ROT, (Float)vehicle.getEntityData().get(VehicleEntity.DELTA_ROT) + steeringSpeed);
      }

      if (!vehicle.forwardInputDown() && !vehicle.backInputDown()) {
         vehicle.getEntityData().set(VehicleEntity.POWER, (Float)vehicle.getEntityData().get(VehicleEntity.POWER) * 0.96F);
      }

      Vec3 delta = vehicle.getDeltaMovement();
      if (vehicle.upInputDown()) {
         delta = delta.add(0.0, liftSpeedRate, 0.0);
      }

      if (vehicle.downInputDown()) {
         delta = delta.add(0.0, -sinkSpeedRate, 0.0);
      }

      delta = delta.add(0.0, buoyancy, 0.0);
      Vec3 viewVec = vehicle.getViewVector(1.0F);
      delta = delta.add(viewVec.scale(((Float)vehicle.getEntityData().get(VehicleEntity.POWER)).floatValue()));
      delta = delta.multiply(1.0F - dragHorizontal, 1.0F - dragVertical, 1.0F - dragHorizontal);
      double horizSpeed = delta.horizontalDistance();
      float currentPower = (Float)vehicle.getEntityData().get(VehicleEntity.POWER);
      if (currentPower > 0.0F && horizSpeed > maxForwardSpeed) {
         delta = new Vec3(delta.x / horizSpeed * maxForwardSpeed, delta.y, delta.z / horizSpeed * maxForwardSpeed);
      } else if (currentPower < 0.0F && horizSpeed > maxBackwardSpeed) {
         delta = new Vec3(delta.x / horizSpeed * maxBackwardSpeed, delta.y, delta.z / horizSpeed * maxBackwardSpeed);
      }

      vehicle.setDeltaMovement(delta);
      float yawDelta = (float)(((Float)vehicle.getEntityData().get(VehicleEntity.DELTA_ROT)).floatValue() * 6.0);
      vehicle.setYRot(vehicle.getYRot() - yawDelta);
      vehicle.getEntityData().set(VehicleEntity.DELTA_ROT, (Float)vehicle.getEntityData().get(VehicleEntity.DELTA_ROT) * 0.85F);
      if (vehicle.level() instanceof ServerLevel) {
         vehicle.consumeEnergy(energyCost);
      }

      if ((Boolean)vehicle.getEntityData().get(VehicleEntity.MAIN_ENGINE_DAMAGED)) {
         vehicle.getEntityData().set(VehicleEntity.POWER, (Float)vehicle.getEntityData().get(VehicleEntity.POWER) * 0.96F);
      }
   }
}
