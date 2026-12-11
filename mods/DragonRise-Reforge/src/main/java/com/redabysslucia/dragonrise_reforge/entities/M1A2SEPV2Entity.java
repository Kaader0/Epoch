package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import javax.annotation.Nonnull;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class M1A2SEPV2Entity extends VehicleEntity {
   public static final EntityDataAccessor<Boolean> TUSK_INSTALLED = SynchedEntityData.defineId(M1A2SEPV2Entity.class, EntityDataSerializers.BOOLEAN);
   private int tuskClickCount = 0;
   private final Float[][] PitchAdjustments = new Float[][]{{150.0F, 180.0F, 17.0F, 0.0F, -10.0F}, {-150.0F, -180.0F, 17.0F, 0.0F, -10.0F}};

   public M1A2SEPV2Entity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TUSK_INSTALLED, false);
   }

   public void addAdditionalSaveData(@Nonnull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("TuskInstalled", this.isTuskInstalled());
   }

   public void readAdditionalSaveData(@Nonnull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("TuskInstalled")) {
         this.setTuskInstalled(compound.getBoolean("TuskInstalled"));
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide() && source.getEntity() instanceof Player player && source.getDirectEntity() == source.getEntity()) {
         this.tuskClickCount++;
         if (this.tuskClickCount >= 10) {
            this.tuskClickCount = 0;
            boolean installed = !this.isTuskInstalled();
            this.setTuskInstalled(installed);
            player.displayClientMessage(
               Component.translatable(installed ? "message.dragonrise_reforge.m1a2sepv2.tusk_installed" : "message.dragonrise_reforge.m1a2sepv2.tusk_removed"),
               true
            );
            this.level().playSound(null, this.blockPosition(), SoundEvents.ITEM_FRAME_REMOVE_ITEM, this.getSoundSource(), 0.8F, 1.2F);
         }

         return false;
      } else {
         return super.hurt(source, amount);
      }
   }

   public boolean isTuskInstalled() {
      return (Boolean)this.entityData.get(TUSK_INSTALLED);
   }

   public void setTuskInstalled(boolean installed) {
      this.entityData.set(TUSK_INSTALLED, installed);
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 100.0F;
   }

   public float getWheelMaxHealth() {
      return 100.0F;
   }

   public float getEngineMaxHealth() {
      return 150.0F;
   }
}
