package com.redabysslucia.dragonrise_reforge.entities.utils;

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.model.VehicleModelReloadListener;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public abstract class DragonriseVehicleBase extends VehicleEntity {
   private boolean wasSplash = this.isSplashDefaultOpen();
   private boolean wasEngineOn;
   private boolean wasMissileRackDeployed;
   private int splashCheckCooldown;
   private boolean gearAnimInitialized;
   private VehicleAnimationInstance<VehicleEntity> skinAnimation;
   private String skinAnimationKey;
   private Object skinAnimationModel;

   public DragonriseVehicleBase(EntityType<?> type, Level level) {
      super(type, level);
   }

   protected boolean isSplashDefaultOpen() {
      return false;
   }

   protected boolean isGearUpByDefault() {
      return false;
   }

   protected boolean swapGearAnimations() {
      return false;
   }

   protected String gearRetractAnimation(String prefix) {
      return prefix + (this.swapGearAnimations() ? ".gear_down" : ".gear_up");
   }

   protected String gearExtendAnimation(String prefix) {
      return prefix + (this.swapGearAnimations() ? ".gear_up" : ".gear_down");
   }

   protected boolean isMissileRackDeployed() {
      return false;
   }

   protected String missileRackDeployAnimation(String prefix) {
      return prefix + ".missile_on";
   }

   protected String missileRackRetractAnimation(String prefix) {
      return prefix + ".missile_off";
   }

   public void baseTick() {
      super.baseTick();
      this.tickGearAnimation();
      this.tickSplashAnimation();
      this.tickEngineAnimation();
      this.tickMissileRackAnimation();
   }

   @Nullable
   protected VehicleAnimationInstance<VehicleEntity> getSkinAnimationInstance() {
      if (!this.level().isClientSide()) {
         return null;
      } else {
         String skinId = this.getSkinId();
         if (skinId != null && !skinId.isBlank()) {
            String key = EntityType.getKey(this.getType()).getPath() + "_" + skinId;
            ResourceLocation modelPath = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "models/bedrock/vehicle/" + key + ".geo.json");
            ResourceLocation animPath = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "animations/bedrock/vehicle/" + key + ".animation.json");
            BakedBedrockModel baked = (BakedBedrockModel)VehicleModelReloadListener.INSTANCE.getModel(modelPath);
            if (baked == null) {
               return null;
            } else if (this.skinAnimation != null && key.equals(this.skinAnimationKey) && this.skinAnimationModel == baked) {
               return this.skinAnimation;
            } else if (VehicleModelReloadListener.INSTANCE.getAnimation(animPath) == null) {
               return null;
            } else {
               this.skinAnimation = new VehicleAnimationInstance(this, animPath);
               this.skinAnimationKey = key;
               this.skinAnimationModel = baked;
               return this.skinAnimation;
            }
         } else {
            return null;
         }
      }
   }

   public VehicleAnimationInstance<VehicleEntity> getAnimationInstance() {
      VehicleAnimationInstance<VehicleEntity> skinAnim = this.getSkinAnimationInstance();
      return skinAnim != null ? skinAnim : super.getAnimationInstance();
   }

   private void tickGearAnimation() {
      if (this.level().isClientSide()) {
         VehicleAnimationInstance<VehicleEntity> animationInstance = this.getAnimationInstance();
         if (animationInstance != null) {
            VehicleAnimationContext<VehicleEntity> ctx = animationInstance.getContext();
            String prefix = "animation." + EntityType.getKey(this.getType()).getPath();
            String retractAnim = this.gearRetractAnimation(prefix);
            String extendAnim = this.gearExtendAnimation(prefix);
            if (!this.gearAnimInitialized) {
               this.gearAnimInitialized = true;
               if (this.isGearUpByDefault() && !this.getWasGearUp() && this.getSynchedGearRot() == 0.0F) {
                  ctx.stopAnimation(retractAnim, 0);
                  ctx.playAnimation(extendAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
               }
            }

            boolean gearUp = this.getGearUp() && this.getSynchedGearRot() > 0.0F && this.getSynchedGearRot() < 1.0F || this.getSynchedGearRot() == 1.0F;
            boolean gearDown = !this.getGearUp() && this.getSynchedGearRot() > 0.0F && this.getSynchedGearRot() < 1.0F || this.getSynchedGearRot() == 0.0F;
            if (gearUp && !this.getWasGearUp()) {
               ctx.stopAnimation(extendAnim, 0);
               ctx.playAnimation(retractAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            } else if (gearDown && this.getWasGearUp()) {
               ctx.stopAnimation(retractAnim, 0);
               ctx.playAnimation(extendAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            }

            this.setWasGearUp(gearUp);
         }
      }
   }

   private void tickSplashAnimation() {
      if (this.level().isClientSide()) {
         if (--this.splashCheckCooldown <= 0) {
            this.splashCheckCooldown = 10;
            VehicleAnimationInstance<VehicleEntity> animationInstance = this.getAnimationInstance();
            if (animationInstance != null) {
               VehicleAnimationContext<VehicleEntity> ctx = animationInstance.getContext();
               boolean inWater = this.isInWater();
               String prefix = "animation." + EntityType.getKey(this.getType()).getPath();
               String splashOn = prefix + ".splash_on";
               String splashOff = prefix + ".splash_off";
               if (inWater && !this.wasSplash) {
                  ctx.stopAnimation(splashOff, 0);
                  ctx.playAnimation(splashOn, AnimationPlayType.PLAY_ONCE_HOLD, 0);
               } else if (!inWater && this.wasSplash) {
                  ctx.stopAnimation(splashOn, 0);
                  ctx.playAnimation(splashOff, AnimationPlayType.PLAY_ONCE_HOLD, 0);
               }

               this.wasSplash = inWater;
            }
         }
      }
   }

   private void tickEngineAnimation() {
      if (this.level().isClientSide()) {
         VehicleAnimationInstance<VehicleEntity> animationInstance = this.getAnimationInstance();
         if (animationInstance != null) {
            VehicleAnimationContext<VehicleEntity> ctx = animationInstance.getContext();
            boolean engineOn = !this.getPassengers().isEmpty() && this.sprintInputDown();
            String prefix = "animation." + EntityType.getKey(this.getType()).getPath();
            String engineOnAnim = prefix + ".engine_on";
            String engineOffAnim = prefix + ".engine_off";
            if (engineOn && !this.wasEngineOn) {
               ctx.stopAnimation(engineOffAnim, 0);
               ctx.playAnimation(engineOnAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            } else if (!engineOn && this.wasEngineOn) {
               ctx.stopAnimation(engineOnAnim, 0);
               ctx.playAnimation(engineOffAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            }

            this.wasEngineOn = engineOn;
         }
      }
   }

   private void tickMissileRackAnimation() {
      if (this.level().isClientSide()) {
         VehicleAnimationInstance<VehicleEntity> animationInstance = this.getAnimationInstance();
         if (animationInstance != null) {
            VehicleAnimationContext<VehicleEntity> ctx = animationInstance.getContext();
            boolean deployed = this.isMissileRackDeployed();
            String prefix = "animation." + EntityType.getKey(this.getType()).getPath();
            String deployAnim = this.missileRackDeployAnimation(prefix);
            String retractAnim = this.missileRackRetractAnimation(prefix);
            if (deployed && !this.wasMissileRackDeployed) {
               ctx.stopAnimation(retractAnim, 0);
               ctx.playAnimation(deployAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            } else if (!deployed && this.wasMissileRackDeployed) {
               ctx.stopAnimation(deployAnim, 0);
               ctx.playAnimation(retractAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            }

            this.wasMissileRackDeployed = deployed;
         }
      }
   }
}
