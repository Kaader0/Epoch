package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class M3A3Entity extends VehicleEntity {
   public static final EntityDataAccessor<Integer> MISSILE_STATE = SynchedEntityData.defineId(M3A3Entity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DEPLOY_TIMER = SynchedEntityData.defineId(M3A3Entity.class, EntityDataSerializers.INT);
   private String lastMissileAnim = "";
   private final Map<UUID, Integer> lastMessageTick = new HashMap<>();

   public M3A3Entity(EntityType<M3A3Entity> type, Level world) {
      super(type, world);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(MISSILE_STATE, 0);
      builder.define(DEPLOY_TIMER, 0);
   }

   private boolean isMoving() {
      Vec3 motion = this.getDeltaMovement();
      return Math.abs(motion.x) > 0.01 || Math.abs(motion.z) > 0.01;
   }

   private boolean anyPassengerHasMissile() {
      for (Entity passenger : this.getPassengers()) {
         int seatIndex = this.getSeatIndex(passenger);
         if (seatIndex >= 0 && this.getSelectedWeapon(seatIndex) == 1) {
            return true;
         }
      }

      return false;
   }

   private void showClientMessage(LivingEntity living, String key) {
      if (this.level().isClientSide && living instanceof Player player && ClientEventHandler.holdFireVehicle) {
         int lastTick = this.lastMessageTick.getOrDefault(player.getUUID(), -100);
         if (this.tickCount - lastTick > 20) {
            this.lastMessageTick.put(player.getUUID(), this.tickCount);
            player.displayClientMessage(Component.translatable(key), true);
         }
      }
   }

   public boolean canShoot(LivingEntity living) {
      int seatIndex = this.getSeatIndex(living);
      if (seatIndex < 0) {
         return super.canShoot(living);
      } else {
         int selectedWeapon = this.getSelectedWeapon(seatIndex);
         if (selectedWeapon != 1) {
            return super.canShoot(living);
         } else if (this.isMoving()) {
            this.showClientMessage(living, "message.dragonrise_reforge.m3a3_stop_to_shoot");
            return false;
         } else if ((Integer)this.entityData.get(MISSILE_STATE) != 2) {
            this.showClientMessage(living, "message.dragonrise_reforge.m3a3_wait_deploy");
            return false;
         } else {
            return super.canShoot(living);
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.tickMissileAnimation();
      } else {
         int currentState = (Integer)this.entityData.get(MISSILE_STATE);
         boolean anyMissileSelected = this.anyPassengerHasMissile();
         boolean moving = this.isMoving();
         if (moving) {
            if (currentState == 2 || currentState == 1) {
               this.entityData.set(MISSILE_STATE, 3);
               this.entityData.set(DEPLOY_TIMER, 30);
            }
         } else if (anyMissileSelected) {
            if (currentState == 0) {
               this.entityData.set(MISSILE_STATE, 1);
               this.entityData.set(DEPLOY_TIMER, 30);
            }
         } else if (currentState == 2 || currentState == 1) {
            this.entityData.set(MISSILE_STATE, 3);
            this.entityData.set(DEPLOY_TIMER, 30);
         }

         if (currentState == 1 || currentState == 3) {
            int timer = (Integer)this.entityData.get(DEPLOY_TIMER) - 1;
            this.entityData.set(DEPLOY_TIMER, timer);
            if (timer <= 0) {
               this.entityData.set(MISSILE_STATE, currentState == 1 ? 2 : 0);
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   private void tickMissileAnimation() {
   }

   public void vehicleShoot(LivingEntity living, UUID uuid, Vec3 targetPos) {
      int seatIndex = this.getSeatIndex(living);
      int selectedWeapon = seatIndex >= 0 ? this.getSelectedWeapon(seatIndex) : -1;
      if (this.level().isClientSide && selectedWeapon == 0) {
         VehicleAnimationInstance<VehicleEntity> ani = this.getAnimationInstance();
         if (ani != null) {
            ani.getContext().playAnimation("animation.m3a3.main_cannon", AnimationPlayType.PLAY_ONCE_STOP, 0);
         }
      }

      if (seatIndex < 0) {
         super.vehicleShoot(living, uuid, targetPos);
      } else if (selectedWeapon != 1) {
         super.vehicleShoot(living, uuid, targetPos);
      } else if (this.isMoving()) {
         if (living instanceof Player player) {
            player.displayClientMessage(Component.translatable("message.dragonrise_reforge.m3a3_stop_to_shoot"), true);
         }
      } else if ((Integer)this.entityData.get(MISSILE_STATE) != 2) {
         if (living instanceof Player player) {
            player.displayClientMessage(Component.translatable("message.dragonrise_reforge.m3a3_wait_deploy"), true);
         }
      } else {
         super.vehicleShoot(living, uuid, targetPos);
      }
   }

   public int getMissileState() {
      return (Integer)this.entityData.get(MISSILE_STATE);
   }

   public int getDeployTimer() {
      return (Integer)this.entityData.get(DEPLOY_TIMER);
   }

   public boolean shouldShowMissileOn(VehicleEntity vehicle, int missileWeaponIndex) {
      for (Entity passenger : vehicle.getPassengers()) {
         int seatIndex = vehicle.getSeatIndex(passenger);
         if (seatIndex >= 0) {
            int currentWeaponIndex = vehicle.getSelectedWeapon(seatIndex);
            if (currentWeaponIndex == missileWeaponIndex) {
               GunData gunData = vehicle.getGunData(seatIndex);
               if (gunData != null && (gunData.ammo.get() > 0 || gunData.backupAmmoCount.get() > 0)) {
                  return true;
               }
            }
         }
      }

      return false;
   }
}
