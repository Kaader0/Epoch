package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ZBL08Entity extends DragonriseVehicleBase {
   private static final EntityDataAccessor<Integer> FLAP_STATE = SynchedEntityData.defineId(ZBL08Entity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FLAP_TIMER = SynchedEntityData.defineId(ZBL08Entity.class, EntityDataSerializers.INT);
   private int lastShootWarningTick = 0;
   private int waterCheckCooldown = 0;

   public ZBL08Entity(EntityType<ZBL08Entity> type, Level world) {
      super(type, world);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FLAP_STATE, 0);
      builder.define(FLAP_TIMER, 0);
   }

   private boolean isMoving() {
      Vec3 motion = this.getDeltaMovement();
      return Math.abs(motion.x) > 0.01 || Math.abs(motion.z) > 0.01;
   }

   public boolean canShoot(LivingEntity living) {
      int seatIndex = this.getSeatIndex(living);
      if (seatIndex < 0) {
         return super.canShoot(living);
      } else {
         int selectedWeapon = this.getSelectedWeapon(seatIndex);
         if (selectedWeapon != 2) {
            return super.canShoot(living);
         } else if (this.isMoving()) {
            if (this.level().isClientSide && living instanceof Player player && this.tickCount - this.lastShootWarningTick > 20) {
               this.lastShootWarningTick = this.tickCount;
               player.displayClientMessage(Component.translatable("message.dragonrise_reforge.zbl08_stop_to_shoot"), true);
            }

            return false;
         } else {
            return super.canShoot(living);
         }
      }
   }

   public void vehicleShoot(LivingEntity living, UUID uuid, Vec3 targetPos) {
      int seatIndex = this.getSeatIndex(living);
      if (seatIndex < 0) {
         super.vehicleShoot(living, uuid, targetPos);
      } else {
         int selectedWeapon = this.getSelectedWeapon(seatIndex);
         if (selectedWeapon != 2) {
            super.vehicleShoot(living, uuid, targetPos);
         } else if (this.isMoving()) {
            if (living instanceof Player player && this.tickCount - this.lastShootWarningTick > 20) {
               player.displayClientMessage(Component.translatable("message.dragonrise_reforge.zbl08_stop_to_shoot"), true);
               this.lastShootWarningTick = this.tickCount;
            }
         } else {
            super.vehicleShoot(living, uuid, targetPos);
         }
      }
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
