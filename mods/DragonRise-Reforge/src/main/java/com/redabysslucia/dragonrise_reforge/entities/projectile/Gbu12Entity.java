package com.redabysslucia.dragonrise_reforge.entities.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Gbu12Entity extends GuidedBombEntity {
   public Gbu12Entity(EntityType<? extends GuidedBombEntity> type, Level level) {
      super(type, level);
      this.setExplosionDamage(325.0F);
      this.setExplosionRadius(8.0F);
   }
}
