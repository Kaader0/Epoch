package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.SyncCameraVehicle;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class WLHGZU23Entity extends SyncCameraVehicle {
   private final Float[][] PitchAdjustments = new Float[][]{{0.0F, 36.0F, 23.0F, 0.0F, -10.0F}, {0.0F, -36.0F, 23.0F, 0.0F, -10.0F}};

   public WLHGZU23Entity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 80.0F;
   }

   public float getWheelMaxHealth() {
      return 60.0F;
   }

   public float getEngineMaxHealth() {
      return 100.0F;
   }
}
