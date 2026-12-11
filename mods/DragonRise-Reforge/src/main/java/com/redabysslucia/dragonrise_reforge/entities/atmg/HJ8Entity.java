package com.redabysslucia.dragonrise_reforge.entities.atmg;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.redabysslucia.dragonrise_reforge.entities.projectile.MissileShellEntity;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import com.redabysslucia.dragonrise_reforge.init.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;

public class HJ8Entity extends VehicleEntity {
   public static final int ROUND_EMPTY = 0;
   public static final int ROUND_LOADED = 1;
   public static final int ROUND_SPENT_TUBE = 2;
   public static final EntityDataAccessor<Boolean> LOADED = SynchedEntityData.defineId(HJ8Entity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> RELOAD_COOLDOWN = SynchedEntityData.defineId(HJ8Entity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> ROUND_STATE = SynchedEntityData.defineId(HJ8Entity.class, EntityDataSerializers.INT);

   public HJ8Entity(EntityType<HJ8Entity> type, Level world) {
      super(type, world);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(LOADED, false);
      builder.define(RELOAD_COOLDOWN, 0);
      builder.define(ROUND_STATE, 0);
   }

   public int roundState() {
      return (Integer)this.entityData.get(ROUND_STATE);
   }

   public void setRoundState(int state) {
      this.entityData.set(ROUND_STATE, state);
      this.entityData.set(LOADED, state == 1);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("State", (Boolean)this.entityData.get(LOADED));
      compound.putInt("RoundState", this.roundState());
      compound.putInt("ReloadCoolDown", (Integer)this.entityData.get(RELOAD_COOLDOWN));
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      int state = compound.contains("RoundState") ? compound.getInt("RoundState") : (compound.getBoolean("State") ? 1 : 0);
      this.setRoundState(state);
      this.entityData.set(RELOAD_COOLDOWN, compound.getInt("ReloadCoolDown"));
   }

   @NotNull
   public InteractionResult interact(Player player, @NotNull InteractionHand hand) {
      GunData gunData = this.getGunData(0);
      if (gunData == null) {
         return InteractionResult.SUCCESS;
      } else {
         int coolDown = (int)Math.ceil(20.0F / (this.vehicleWeaponRpm(0) / 60.0F));
         if (gunData.hasEnoughAmmoToShoot(player)) {
            if (this.roundState() != 1) {
               this.setRoundState(1);
            }

            return super.interact(player, hand);
         } else {
            if (this.roundState() == 1) {
               this.setRoundState(0);
            }

            if (!gunData.selectedAmmoConsumer().isAmmoItem(player.getMainHandItem())) {
               return super.interact(player, hand);
            } else if (this.level() instanceof ServerLevel serverLevel) {
               if ((Integer)this.entityData.get(RELOAD_COOLDOWN) > 0) {
                  player.displayClientMessage(
                     Component.literal(
                        FormatTool.format1DZ((coolDown - (Integer)this.entityData.get(RELOAD_COOLDOWN)) / 20.0) + " / " + FormatTool.format1DZ(coolDown / 20.0)
                     ),
                     true
                  );
                  return InteractionResult.SUCCESS;
               } else {
                  int magazineBefore = gunData.ammo.get();
                  IItemHandler container = (IItemHandler)this.getCapability(ItemHandler.ENTITY);
                  boolean fromContainer = container != null && gunData.countBackupAmmo(container) > 0;
                  gunData.cachedBackupAmmo = -1;
                  this.modifyGunData(0, data -> data.reloadAmmo((Entity)(fromContainer ? this : player)));
                  if (gunData.ammo.get() > magazineBefore) {
                     this.setRoundState(1);
                     serverLevel.playSound(
                        null, this.getOnPos(), (SoundEvent)ModSounds.TYPE_63_RELOAD.get(), SoundSource.PLAYERS, 1.0F, this.random.nextFloat() * 0.1F + 0.9F
                     );
                     return InteractionResult.SUCCESS;
                  } else {
                     player.displayClientMessage(Component.literal("§c没有可用弹药（手持该弹药右键，或先把弹药放进发射器弹仓）"), true);
                     return super.interact(player, hand);
                  }
               }
            } else {
               return InteractionResult.SUCCESS;
            }
         }
      }
   }

   private void ejectMissileShell(LivingEntity shooter) {
      if (this.level() instanceof ServerLevel serverLevel) {
         EntityType var8 = (EntityType)ModEntities.MISSILE_SHELL.get();
         MissileShellEntity shell = new MissileShellEntity(var8, serverLevel);
         Vec3 back = this.getBarrelVector(1.0F).scale(-1.0);
         Vec3 spawnPos = this.getShootPos(shooter, 1.0F).add(back.scale(0.75));
         Vec3 velocity = back.scale(0.55).add(0.0, 0.18, 0.0);
         shell.eject(spawnPos, velocity);
         serverLevel.addFreshEntity(shell);
      }
   }

   public void baseTick() {
      super.baseTick();
      if ((Integer)this.entityData.get(RELOAD_COOLDOWN) > 0) {
         this.entityData.set(RELOAD_COOLDOWN, (Integer)this.entityData.get(RELOAD_COOLDOWN) - 1);
      }

      if (!this.level().isClientSide && this.roundState() != 1) {
         GunData data = this.getGunData(0);
         if (data != null && data.ammo.get() > 0) {
            this.setRoundState(1);
         }
      }
   }

   @NotNull
   public List<ItemStack> getRetrieveItems() {
      ArrayList<ItemStack> list = new ArrayList<>();
      list.add(new ItemStack((ItemLike)ModItems.HJ8_DEPLOYER.get()));
      GunData data = this.getGunData(0);
      if (this.roundState() == 1 && data != null) {
         ItemStack stack = data.selectedAmmoConsumer().stack().copyWithCount(data.withdrawAmmoCount());
         if (!stack.isEmpty()) {
            list.add(stack.copy());
         }
      }

      return list;
   }

   public void vehicleShoot(LivingEntity living, String weaponName, Vec3 targetPos) {
      super.vehicleShoot(living, weaponName, targetPos);
      this.onFired(living);
   }

   public void vehicleShoot(LivingEntity living, String weaponName, UUID uuid, Vec3 targetPos) {
      super.vehicleShoot(living, weaponName, uuid, targetPos);
      this.onFired(living);
   }

   public void vehicleShoot(LivingEntity living, UUID uuid, Vec3 targetPos) {
      super.vehicleShoot(living, uuid, targetPos);
      this.onFired(living);
   }

   private void onFired(LivingEntity living) {
      this.setRoundState(0);
      this.ejectMissileShell(living);
      Vec3 barrelVector = this.getBarrelVector(1.0F);
      Vec3 pos = this.getShootPos(living, 1.0F).add(barrelVector.scale(-0.5));
      AABB ab = new AABB(pos, pos).inflate(0.75).move(barrelVector.scale(-2.0)).expandTowards(barrelVector.scale(-5.0));
      int coolDown = (int)Math.ceil(20.0F / (this.vehicleWeaponRpm(0) / 60.0F));
      this.entityData.set(RELOAD_COOLDOWN, coolDown);

      for (Entity entity : this.level()
         .getEntities(EntityTypeTest.forClass(Entity.class), ab, target -> target != this && target != this.getFirstPassenger() && target.getVehicle() == null)) {
         entity.hurt(ModDamageTypes.causeBurnDamage(entity.level().registryAccess(), living), 30.0F - 2.0F * entity.distanceTo(this));
         double force = 4.0 - 0.7 * entity.distanceTo(this);
         entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z);
      }

      if (this.level() instanceof ServerLevel serverLevel) {
         ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector.scale(-1.0), pos, serverLevel, this);
         ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, pos, serverLevel, this);
      }
   }
}
