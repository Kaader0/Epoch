package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.SyncCameraVehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class ChurchillVIIEntity extends SyncCameraVehicle {
   public ChurchillVIIEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 130.0F;
   }

   public float getWheelMaxHealth() {
      return 110.0F;
   }

   public float getEngineMaxHealth() {
      return 190.0F;
   }
}
