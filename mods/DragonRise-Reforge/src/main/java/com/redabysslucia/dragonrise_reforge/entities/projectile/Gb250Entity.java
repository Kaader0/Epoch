package com.redabysslucia.dragonrise_reforge.entities.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Gb250Entity extends GuidedBombEntity {
   public Gb250Entity(EntityType<? extends Gb250Entity> type, Level level) {
      super(type, level);
      this.setExplosionDamage(325.0F);
      this.setExplosionRadius(8.0F);
   }

   @Override
   protected void updateTarget() {
      if (this.getGuideType() == 1) {
         this.currentTarget = this.getTargetPos();
      }
   }
}
