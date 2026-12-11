package com.redabysslucia.dragonrise_reforge.entities.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Gb500Entity extends GuidedBombEntity {
   public Gb500Entity(EntityType<? extends Gb500Entity> type, Level level) {
      super(type, level);
   }

   @Override
   protected double getCorrectionDegreesPerTick() {
      return 3.75;
   }
}
