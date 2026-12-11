package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class K1a1Entity extends DragonriseVehicleBase {
   public K1a1Entity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 150.0F;
   }

   public float getWheelMaxHealth() {
      return 130.0F;
   }

   public float getEngineMaxHealth() {
      return 160.0F;
   }
}
