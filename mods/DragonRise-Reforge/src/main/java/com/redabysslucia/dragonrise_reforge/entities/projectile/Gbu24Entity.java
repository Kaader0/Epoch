package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Gbu24Entity extends GuidedBombEntity {
   private final BasicProjectileAnimationInstance<?> anim = this.level().isClientSide ? new BasicProjectileAnimationInstance(this, false) : null;

   public Gbu24Entity(EntityType<? extends Gbu24Entity> type, Level level) {
      super(type, level);
   }

   @Override
   protected double getCorrectionDegreesPerTick() {
      return 3.75;
   }

   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return this.anim;
   }
}
