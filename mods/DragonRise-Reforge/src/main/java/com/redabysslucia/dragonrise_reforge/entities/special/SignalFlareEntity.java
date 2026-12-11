package com.redabysslucia.dragonrise_reforge.entities.special;

import com.redabysslucia.dragonrise_reforge.client.particle.SignalSmokeOption;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SignalFlareEntity extends Entity {
   private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(SignalFlareEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> SMOKE_SECONDS = SynchedEntityData.defineId(SignalFlareEntity.class, EntityDataSerializers.FLOAT);
   private int burningTicks;
   private boolean landed;
   private int groundedTicks;

   public SignalFlareEntity(EntityType<? extends SignalFlareEntity> type, Level level) {
      super(type, level);
      this.blocksBuilding = true;
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(COLOR, 16777215);
      builder.define(SMOKE_SECONDS, 20.0F);
   }

   public void setSmokeColor(int rgb) {
      this.entityData.set(COLOR, rgb);
   }

   public void setSmokeSeconds(float seconds) {
      this.entityData.set(SMOKE_SECONDS, Math.max(1.0F, seconds));
   }

   public int getSmokeColor() {
      return (Integer)this.entityData.get(COLOR);
   }

   public float getSmokeSeconds() {
      return (Float)this.entityData.get(SMOKE_SECONDS);
   }

   public boolean isLanded() {
      return this.landed;
   }

   public void launch(Vec3 direction, float power) {
      Vec3 vel = direction.scale(1.5F * power + 0.2F).add(0.0, 0.5 * power + 0.2, 0.0);
      this.setDeltaMovement(vel);
      this.hasImpulse = true;
      if (!this.level().isClientSide()) {
         this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.6F, 1.2F);
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         ServerLevel serverLevel = (ServerLevel)this.level();
         if (!this.landed) {
            Vec3 vel = this.getDeltaMovement();
            vel = vel.add(0.0, -0.04, 0.0);
            this.setDeltaMovement(vel);
            this.move(MoverType.SELF, vel);
            this.setDeltaMovement(vel.scale(0.98));
            if (this.onGround()) {
               this.landed = true;
               this.groundedTicks = 0;
               this.burningTicks = 0;
            }

            if (this.tickCount > 100) {
               this.landed = true;
               this.groundedTicks = 0;
               this.burningTicks = 0;
            }
         } else {
            int maxBurningTicks = (int)(this.getSmokeSeconds() * 20.0F);
            if (this.burningTicks >= maxBurningTicks) {
               this.discard();
            } else {
               this.burningTicks++;
               if (this.groundedTicks < 1) {
                  this.groundedTicks++;
                  this.setDeltaMovement(Vec3.ZERO);
               } else {
                  this.setDeltaMovement(Vec3.ZERO);
               }

               int color = this.getSmokeColor();
               float r = (color >> 16 & 0xFF) / 255.0F;
               float g = (color >> 8 & 0xFF) / 255.0F;
               float b = (color & 0xFF) / 255.0F;
               int puffs = 4;

               for (ServerPlayer viewer : serverLevel.players()) {
                  for (int i = 0; i < puffs; i++) {
                     double ox = (this.random.nextDouble() - 0.5) * 0.15;
                     double oz = (this.random.nextDouble() - 0.5) * 0.15;
                     double y = this.getY() + 0.3 + this.random.nextDouble() * 0.4;
                     serverLevel.sendParticles(
                        viewer,
                        new SignalSmokeOption(r, g, b),
                        true,
                        this.getX() + ox,
                        y,
                        this.getZ() + oz,
                        1,
                        0.0,
                        0.3 + this.random.nextDouble() * 0.2,
                        0.0,
                        0.0
                     );
                  }
               }
            }
         }
      }
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("Color", this.getSmokeColor());
      tag.putFloat("SmokeSeconds", this.getSmokeSeconds());
      tag.putBoolean("Landed", this.landed);
      tag.putInt("BurningTicks", this.burningTicks);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      if (tag.contains("Color")) {
         this.entityData.set(COLOR, tag.getInt("Color"));
      }

      if (tag.contains("SmokeSeconds")) {
         this.entityData.set(SMOKE_SECONDS, tag.getFloat("SmokeSeconds"));
      }

      if (tag.contains("Landed")) {
         this.landed = tag.getBoolean("Landed");
      }

      if (tag.contains("BurningTicks")) {
         this.burningTicks = tag.getInt("BurningTicks");
      }
   }

   public boolean isAttackable() {
      return true;
   }
}
