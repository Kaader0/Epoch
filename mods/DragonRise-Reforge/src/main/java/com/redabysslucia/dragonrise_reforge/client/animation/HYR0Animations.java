package com.redabysslucia.dragonrise_reforge.client.animation;

import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.entities.HYR0Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class HYR0Animations {
   public static final String TREE_ON = "animation.turn_to_tree.on";
   public static final String TREE_OFF = "animation.turn_to_tree.off";
   public static final String CANNON_FIRE = "animation.cannon.fire";
   public static final String MAIN_MG_FIRE = "animation.main_machine_gun.idle";
   public static final String PASSENGER_MG_FIRE = "animation.passenger_machine_gun.fire";
   public static final String PASSENGER_MG_IDLE = "animation.passenger_machine_gun.idle";

   private HYR0Animations() {
   }

   public static void playTurnToTree(HYR0Entity entity, boolean toTree) {
      VehicleAnimationInstance<VehicleEntity> anim = entity.getAnimationInstance();
      if (anim != null) {
         VehicleAnimationContext<VehicleEntity> context = anim.getContext();
         if (toTree) {
            context.playAnimation("animation.turn_to_tree.on", com.atsuishio.superbwarfare.client.animation.AnimationPlayType.PLAY_ONCE_HOLD, 0);
            context.stopAnimation("animation.turn_to_tree.off", 0);
         } else {
            context.stopAnimation("animation.turn_to_tree.on", 0);
            context.stopAnimation("animation.turn_to_tree.off", 0);
         }
      }
   }

   public static void setFiring(HYR0Entity entity, String animation, boolean loop, boolean firing) {
      VehicleAnimationInstance<VehicleEntity> anim = entity.getAnimationInstance();
      if (anim != null) {
         VehicleAnimationContext<VehicleEntity> context = anim.getContext();
         if (firing) {
            context.playAnimation(
               animation,
               loop
                  ? com.atsuishio.superbwarfare.client.animation.AnimationPlayType.LOOP
                  : com.atsuishio.superbwarfare.client.animation.AnimationPlayType.PLAY_ONCE_STOP,
               0
            );
         } else if (loop) {
            context.stopAnimation(animation, 4);
         }
      }
   }

   public static void suppressAutoIdle(HYR0Entity entity) {
      VehicleAnimationInstance<VehicleEntity> anim = entity.getAnimationInstance();
      if (anim != null) {
         VehicleAnimationContext<VehicleEntity> context = anim.getContext();
         context.stopAnimation("animation.passenger_machine_gun.idle", 0);
         context.stopAnimation("animation.main_machine_gun.idle", 0);
      }
   }
}
