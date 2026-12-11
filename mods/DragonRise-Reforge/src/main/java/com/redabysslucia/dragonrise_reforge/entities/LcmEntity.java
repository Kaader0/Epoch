package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class LcmEntity extends DragonriseVehicleBase {
   public LcmEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public float getTurretMaxHealth() {
      return 60.0F;
   }

   public float getWheelMaxHealth() {
      return 80.0F;
   }

   public float getEngineMaxHealth() {
      return 90.0F;
   }
}
