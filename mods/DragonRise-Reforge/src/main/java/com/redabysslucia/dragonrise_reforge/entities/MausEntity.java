package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.SyncCameraVehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class MausEntity extends SyncCameraVehicle {
   public MausEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 180.0F;
   }

   public float getWheelMaxHealth() {
      return 150.0F;
   }

   public float getEngineMaxHealth() {
      return 220.0F;
   }
}
