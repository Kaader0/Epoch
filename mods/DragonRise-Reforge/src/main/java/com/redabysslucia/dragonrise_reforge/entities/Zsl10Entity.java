package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.SyncCameraVehicle;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Zsl10Entity extends SyncCameraVehicle {
   private static final EntityDataAccessor<Integer> FLAP_STATE = SynchedEntityData.defineId(Zsl10Entity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FLAP_TIMER = SynchedEntityData.defineId(Zsl10Entity.class, EntityDataSerializers.INT);
   private int waterCheckCooldown = 0;

   public Zsl10Entity(EntityType<Zsl10Entity> type, Level world) {
      super(type, world);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FLAP_STATE, 0);
      builder.define(FLAP_TIMER, 0);
   }

   @Override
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

         if (--this.waterCheckCooldown <= 0) {
            this.waterCheckCooldown = 10;
            state = (Integer)this.entityData.get(FLAP_STATE);
            boolean inWater = this.isInWater();
            if (inWater && state == 0) {
               this.entityData.set(FLAP_STATE, 1);
               this.entityData.set(FLAP_TIMER, 23);
            } else if (!inWater && (state == 1 || state == 2)) {
               this.entityData.set(FLAP_STATE, 3);
               this.entityData.set(FLAP_TIMER, 25);
            }
         }
      }
   }
}
