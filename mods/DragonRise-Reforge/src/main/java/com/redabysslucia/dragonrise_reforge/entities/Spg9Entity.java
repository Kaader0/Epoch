package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Spg9Entity extends DragonriseVehicleBase {
   private static final String FIRE_ANIM = "animation.model.new";
   private static final String RETURN_ANIM = "animation.model.new2";
   private static final int FIRE_ANIM_TICKS = 67;
   private int fireAnimTimer;

   public Spg9Entity(EntityType<?> type, Level world) {
      super(type, world);
   }

   public void playFireAnimation() {
      VehicleAnimationInstance<VehicleEntity> ani = this.getAnimationInstance();
      if (ani != null) {
         VehicleAnimationContext<VehicleEntity> ctx = ani.getContext();
         ctx.stopAnimation("animation.model.new2", 0);
         ctx.playAnimation("animation.model.new", AnimationPlayType.PLAY_ONCE_HOLD, 0);
         this.fireAnimTimer = 67;
      }
   }

   @Override
   public void baseTick() {
      super.baseTick();
      if (this.level().isClientSide && this.fireAnimTimer > 0 && --this.fireAnimTimer == 0) {
         VehicleAnimationInstance<VehicleEntity> ani = this.getAnimationInstance();
         if (ani != null) {
            VehicleAnimationContext<VehicleEntity> ctx = ani.getContext();
            ctx.stopAnimation("animation.model.new", 0);
            ctx.playAnimation("animation.model.new2", AnimationPlayType.PLAY_ONCE_HOLD, 0);
         }
      }
   }
}
