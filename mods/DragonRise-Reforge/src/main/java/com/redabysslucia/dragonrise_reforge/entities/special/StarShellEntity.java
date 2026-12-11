package com.redabysslucia.dragonrise_reforge.entities.special;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StarShellEntity extends Entity {
   public static final double LIGHT_RADIUS = 72.0;
   public static final int BURN_TICKS = 900;
   private static final EntityDataAccessor<Boolean> HOVERING = SynchedEntityData.defineId(StarShellEntity.class, EntityDataSerializers.BOOLEAN);
   private int lifeTicks;

   public StarShellEntity(EntityType<? extends StarShellEntity> type, Level level) {
      super(type, level);
      this.blocksBuilding = true;
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(HOVERING, false);
   }

   public void setHovering(boolean hovering) {
      this.entityData.set(HOVERING, hovering);
   }

   public boolean isHovering() {
      return (Boolean)this.entityData.get(HOVERING);
   }

   public int getRemainingBurnTicks() {
      return this.level().isClientSide() ? -1 : 900 - this.lifeTicks;
   }

   public void launch(Vec3 look, float power) {
      Vec3 vel = look.normalize().scale(1.2 + 0.5 * power);
      this.setDeltaMovement(vel);
      this.hasImpulse = true;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         ServerLevel serverLevel = (ServerLevel)this.level();
         if (this.isHovering()) {
            if (++this.lifeTicks >= 900) {
               this.discard();
            } else {
               this.setDeltaMovement(Vec3.ZERO);

               for (ServerPlayer viewer : serverLevel.players()) {
                  serverLevel.sendParticles(viewer, ParticleTypes.FIREWORK, true, this.getX(), this.getY() - 0.2, this.getZ(), 1, 0.06, 0.15, 0.06, 0.01);
                  if (this.lifeTicks % 5 == 0) {
                     serverLevel.sendParticles(viewer, ParticleTypes.SMOKE, true, this.getX(), this.getY(), this.getZ(), 1, 0.0, 0.3, 0.0, 0.0);
                  }
               }
            }
         } else {
            Vec3 vel = this.getDeltaMovement();
            vel = vel.add(0.0, -0.03, 0.0);
            this.setDeltaMovement(vel);
            this.move(MoverType.SELF, vel);
            this.setDeltaMovement(vel.scale(0.995));
            if (this.tickCount % 2 == 0) {
               for (ServerPlayer viewerx : serverLevel.players()) {
                  serverLevel.sendParticles(viewerx, ParticleTypes.FIREWORK, true, this.getX(), this.getY(), this.getZ(), 2, 0.1, 0.1, 0.1, 0.02);
               }
            }

            boolean hitWall = this.horizontalCollision || this.verticalCollision;
            boolean falling = this.getDeltaMovement().y <= 0.0 && this.tickCount > 12;
            if (this.onGround() || hitWall || falling || this.tickCount > 120) {
               this.startHover();
            }
         }
      }
   }

   private void startHover() {
      this.setHovering(true);
      this.setDeltaMovement(Vec3.ZERO);
      Vec3 pos = this.position();
      double nx = pos.x;
      double ny = pos.y;
      double nz = pos.z;
      if (this.onGround()) {
         ny = Math.floor(pos.y) + 0.6;
      }

      if (this.horizontalCollision) {
         nx = Math.floor(pos.x) + 0.5;
         nz = Math.floor(pos.z) + 0.5;
         ny = Math.max(ny, Math.floor(ny) + 0.4);
      }

      this.setPos(nx, ny, nz);
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      tag.putBoolean("Hovering", this.isHovering());
      tag.putInt("LifeTicks", this.lifeTicks);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      if (tag.contains("Hovering")) {
         this.setHovering(tag.getBoolean("Hovering"));
      }

      if (tag.contains("LifeTicks")) {
         this.lifeTicks = tag.getInt("LifeTicks");
      }
   }

   public boolean isAttackable() {
      return true;
   }
}
