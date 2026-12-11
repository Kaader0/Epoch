package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Zbd05Entity extends DragonriseVehicleBase {
   public Zbd05Entity(EntityType<Zbd05Entity> type, Level world) {
      super(type, world);
   }

   @Override
   protected boolean isSplashDefaultOpen() {
      return true;
   }

   public void travel() {
      super.travel();
      if (!this.level().isClientSide && this.isInFluidType()) {
         float power = (Float)this.entityData.get(VehicleEntity.POWER);
         Vec3 viewVec = this.getViewVector(1.0F).normalize();
         Vec3 delta = this.getDeltaMovement();
         delta = delta.multiply(1.06, 1.0, 1.06);
         this.setDeltaMovement(delta.add(viewVec.scale(power * 0.35)));
      }
   }
}
