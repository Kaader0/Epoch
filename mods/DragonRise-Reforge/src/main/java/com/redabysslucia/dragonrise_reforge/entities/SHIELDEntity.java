package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SHIELDEntity extends DragonriseVehicleBase {
   private static final EntityDataAccessor<Float> TARGET_YAW = SynchedEntityData.defineId(SHIELDEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TARGET_PITCH = SynchedEntityData.defineId(SHIELDEntity.class, EntityDataSerializers.FLOAT);

   public SHIELDEntity(EntityType<SHIELDEntity> type, Level world) {
      super(type, world);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TARGET_YAW, this.getYRot());
      builder.define(TARGET_PITCH, this.getXRot());
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("TargetPitch", (Float)this.entityData.get(TARGET_PITCH));
      compound.putFloat("TargetYaw", (Float)this.entityData.get(TARGET_YAW));
   }

   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("TargetPitch")) {
         this.entityData.set(TARGET_PITCH, compound.getFloat("TargetPitch"));
      }

      if (compound.contains("TargetYaw")) {
         this.entityData.set(TARGET_YAW, compound.getFloat("TargetYaw"));
      }
   }

   @NotNull
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      InteractionResult result = super.interact(player, hand);
      if (result != InteractionResult.PASS) {
         return result;
      } else if (player.isShiftKeyDown()) {
         this.entityData.set(TARGET_YAW, player.getYRot());
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.FAIL;
      }
   }

   public void travel() {
      super.travel();
      float diffY = Mth.wrapDegrees((Float)this.entityData.get(TARGET_YAW) - this.getYRot());
      float diffX = Mth.wrapDegrees((Float)this.entityData.get(TARGET_PITCH) - this.getXRot());
      this.setYRot(this.getYRot() + Mth.clamp(0.5F * diffY, -20.0F, 20.0F));
      this.setXRot(this.getXRot() + Mth.clamp(0.5F * diffX, -20.0F, 20.0F));
   }
}
