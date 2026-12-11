package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class TigerEntity extends DragonriseVehicleBase {
   public TigerEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 120.0F;
   }

   public float getWheelMaxHealth() {
      return 100.0F;
   }

   public float getEngineMaxHealth() {
      return 180.0F;
   }
}
