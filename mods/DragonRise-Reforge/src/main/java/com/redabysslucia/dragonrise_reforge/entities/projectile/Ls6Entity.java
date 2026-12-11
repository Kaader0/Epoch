package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Ls6Entity extends GuidedBombEntity {
   private final BasicProjectileAnimationInstance<?> anim = this.level().isClientSide ? new BasicProjectileAnimationInstance(this, false) : null;

   public Ls6Entity(EntityType<? extends Ls6Entity> type, Level level) {
      super(type, level);
   }

   @Override
   protected double getCorrectionDegreesPerTick() {
      return 15.0;
   }

   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return this.anim;
   }

   @Override
   protected void updateTarget() {
      if (this.getGuideType() == 1) {
         this.currentTarget = this.getTargetPos();
      }
   }
}
