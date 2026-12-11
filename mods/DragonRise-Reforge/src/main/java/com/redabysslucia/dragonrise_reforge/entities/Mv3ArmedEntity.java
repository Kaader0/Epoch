package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Mv3ArmedEntity extends VehicleEntity {
   private static final int CANGGAI_SEAT_INDEX = 4;
   private boolean wasCanggaiOpen;

   public Mv3ArmedEntity(EntityType<Mv3ArmedEntity> type, Level world) {
      super(type, world);
   }

   public void baseTick() {
      super.baseTick();
      this.tickCanggaiAnimation();
   }

   private void tickCanggaiAnimation() {
      if (this.level().isClientSide()) {
         VehicleAnimationInstance<VehicleEntity> animationInstance = this.getAnim();
         if (animationInstance != null) {
            VehicleAnimationContext<VehicleEntity> ctx = animationInstance.getContext();
            boolean occupied = false;

            for (Entity passenger : this.getPassengers()) {
               if (this.getSeatIndex(passenger) == 4) {
                  occupied = true;
                  break;
               }
            }

            String openAnim = "animation.mv3_armed.canggai_open";
            String closeAnim = "animation.mv3_armed.canggai_close";
            if (occupied && !this.wasCanggaiOpen) {
               ctx.stopAnimation(closeAnim, 0);
               ctx.playAnimation(openAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            } else if (!occupied && this.wasCanggaiOpen) {
               ctx.stopAnimation(openAnim, 0);
               ctx.playAnimation(closeAnim, AnimationPlayType.PLAY_ONCE_HOLD, 0);
            }

            this.wasCanggaiOpen = occupied;
         }
      }
   }
}
