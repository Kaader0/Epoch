package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Ba10Entity extends DragonriseVehicleBase {
   public Ba10Entity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public float getTurretMaxHealth() {
      return 60.0F;
   }

   public float getWheelMaxHealth() {
      return 50.0F;
   }

   public float getEngineMaxHealth() {
      return 80.0F;
   }
}
