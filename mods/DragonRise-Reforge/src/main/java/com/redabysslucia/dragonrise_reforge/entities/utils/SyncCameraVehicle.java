package com.redabysslucia.dragonrise_reforge.entities.utils;

import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class SyncCameraVehicle extends DragonriseVehicleBase {
   private final Random random = new Random();
   private int shakeCooldown = 0;
   private int shakeDuration = 0;
   private float currentShakeIntensity = 0.0F;
   private float shakePhase = 0.0F;
   private float prevShakePitch = 0.0F;
   private float prevShakeRoll = 0.0F;
   private float shakePitch = 0.0F;
   private float shakeRoll = 0.0F;
   private float vehicleBaseXRot = 0.0F;
   private float vehicleBaseRoll = 0.0F;

   public SyncCameraVehicle(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.resetShake();
   }

   public void tick() {
      super.tick();
      this.prevShakePitch = this.shakePitch;
      this.prevShakeRoll = this.shakeRoll;
      this.updateVehicleShake();
      this.applyShakeToVehicle();
   }

   private void updateVehicleShake() {
      Vec3 motion = this.getDeltaMovement();
      double speed = motion.length();
      if (speed <= 0.1) {
         if (this.shakeDuration > 0) {
            this.shakeDuration--;
            this.calculateShake();
         } else {
            this.shakePitch *= 0.9F;
            this.shakeRoll *= 0.9F;
            if (Math.abs(this.shakePitch) < 0.01F) {
               this.shakePitch = 0.0F;
            }

            if (Math.abs(this.shakeRoll) < 0.01F) {
               this.shakeRoll = 0.0F;
            }
         }
      } else {
         if (this.shakeDuration > 0) {
            this.shakeDuration--;
            this.shakePhase += 0.3F;
            this.calculateShake();
            if (this.shakeDuration == 0) {
               this.resetShake();
            }
         } else {
            this.shakeCooldown--;
            this.shakePitch *= 0.9F;
            this.shakeRoll *= 0.9F;
            if (Math.abs(this.shakePitch) < 0.01F) {
               this.shakePitch = 0.0F;
            }

            if (Math.abs(this.shakeRoll) < 0.01F) {
               this.shakeRoll = 0.0F;
            }

            if (this.shakeCooldown <= 0) {
               this.startShake();
            }
         }
      }
   }

   private void applyShakeToVehicle() {
      float deltaPitch = this.shakePitch - this.prevShakePitch;
      float deltaRoll = this.shakeRoll - this.prevShakeRoll;
      this.setXRot(this.getXRot() + deltaPitch);
      this.setRoll(this.getRoll() + deltaRoll);
   }

   private void startShake() {
      float speedFactor = (float)Math.min(this.getDeltaMovement().length() * 1.0, 2.0);
      this.currentShakeIntensity = (this.random.nextFloat() * 0.6F + 0.6F) * speedFactor;
      int durationBase = this.random.nextInt(5) + 6;
      int durationBonus = (int)(speedFactor * 6.0F);
      this.shakeDuration = durationBase + durationBonus;
      this.shakePhase = this.random.nextFloat() * (float) Math.PI * 2.0F;
   }

   private void resetShake() {
      this.shakeCooldown = this.random.nextInt(9) + 4;
      this.shakeDuration = 0;
      this.currentShakeIntensity = 0.0F;
   }

   private void calculateShake() {
      float bumpX = (float)Math.sin(this.shakePhase) * this.currentShakeIntensity;
      float direction = this.getMovementDirection();
      float bumpY = (float)Math.cos(this.shakePhase * 1.5F) * this.currentShakeIntensity * 2.0F * direction;
      this.shakeRoll = bumpX * 0.5F;
      this.shakePitch = bumpY;
   }

   private float getMovementDirection() {
      Vec3 motion = this.getDeltaMovement();
      double yaw = this.getYRot() * (Math.PI / 180.0);
      double forwardX = -Math.sin(yaw);
      double forwardZ = Math.cos(yaw);
      double dotProduct = motion.x * forwardX + motion.z * forwardZ;
      return dotProduct > 0.0 ? 1.0F : -1.0F;
   }

   public float getInterpolatedShakePitch(float partialTicks) {
      return Mth.lerp(partialTicks, this.prevShakePitch, this.shakePitch);
   }

   public float getInterpolatedShakeRoll(float partialTicks) {
      return Mth.lerp(partialTicks, this.prevShakeRoll, this.shakeRoll);
   }
}
