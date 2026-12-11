package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ZBD04AEntity extends VehicleEntity {
   private static final EntityDataAccessor<Integer> FLAP_STATE = SynchedEntityData.defineId(ZBD04AEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FLAP_TIMER = SynchedEntityData.defineId(ZBD04AEntity.class, EntityDataSerializers.INT);
   private int lastFlapCheckTick = 0;

   public ZBD04AEntity(EntityType<ZBD04AEntity> type, Level world) {
      super(type, world);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FLAP_STATE, 0);
      builder.define(FLAP_TIMER, 0);
   }

   public void travel() {
      super.travel();
      if (!this.level().isClientSide && this.isInFluidType() && !this.onGround()) {
         float power = (Float)this.entityData.get(VehicleEntity.POWER);
         Vec3 viewVec = this.getViewVector(1.0F).normalize();
         this.setDeltaMovement(this.getDeltaMovement().add(viewVec.scale(power * 0.004)));
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         int state = (Integer)this.entityData.get(FLAP_STATE);
         if (state == 1 || state == 3) {
            int timer = (Integer)this.entityData.get(FLAP_TIMER) - 1;
            this.entityData.set(FLAP_TIMER, timer);
            if (timer <= 0) {
               this.entityData.set(FLAP_STATE, state == 1 ? 2 : 0);
            }
         }

         if (this.tickCount - this.lastFlapCheckTick >= 10) {
            this.lastFlapCheckTick = this.tickCount;
            state = (Integer)this.entityData.get(FLAP_STATE);
            boolean inWater = this.isInWater();
            if (inWater && state == 0) {
               this.entityData.set(FLAP_STATE, 1);
               this.entityData.set(FLAP_TIMER, 20);
            } else if (!inWater && (state == 1 || state == 2)) {
               this.entityData.set(FLAP_STATE, 3);
               this.entityData.set(FLAP_TIMER, 20);
            }
         }
      }
   }
}
