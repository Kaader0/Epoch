package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class T26bEntity extends DragonriseVehicleBase {
   public T26bEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 70.0F;
   }

   public float getWheelMaxHealth() {
      return 60.0F;
   }

   public float getEngineMaxHealth() {
      return 90.0F;
   }
}
