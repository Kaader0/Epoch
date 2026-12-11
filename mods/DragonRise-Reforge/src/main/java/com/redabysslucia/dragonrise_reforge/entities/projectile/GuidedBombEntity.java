package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.atsuishio.superbwarfare.entity.projectile.BasicGeoProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public abstract class GuidedBombEntity extends MissileProjectile implements BasicGeoProjectileEntity {
   private static final EntityDataAccessor<Boolean> LOCKED = SynchedEntityData.defineId(GuidedBombEntity.class, EntityDataSerializers.BOOLEAN);
   private static final double LASER_SEEK_DISTANCE = 1024.0;
   protected Vec3 currentTarget = null;

   public boolean isLocked() {
      return (Boolean)this.entityData.get(LOCKED);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(LOCKED, false);
   }

   protected double getCorrectionDegreesPerTick() {
      return 5.0;
   }

   public GuidedBombEntity(EntityType<? extends GuidedBombEntity> type, Level level) {
      super(type, level);
      this.setExplosionDamage(1300.0F);
      this.setExplosionRadius(32.0F);
      this.setDistracted(false);
   }

   public boolean isNoGravity() {
      return false;
   }

   public float getCustomGravity() {
      return this.getGravityValue();
   }

   public boolean canPassThroughFluid() {
      return true;
   }

   public Item getDefaultItem() {
      return (Item)ModItems.LARGE_AERIAL_BOMB.get();
   }

   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.SHELL_FLY.get();
   }

   public float getVolume() {
      return 0.7F;
   }

   public float getMaxHealth() {
      return 90.0F;
   }

   public void distractedByDecoy() {
   }

   public void afterHitEntity(EntityHitResult result) {
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (entity != owner && (owner == null || entity != owner.getVehicle()) && !(entity instanceof AerialBombEntity)) {
         if (this.level() instanceof ServerLevel) {
            this.destroyNearbyBlocks(result.getLocation());
            this.causeExplode(result.getLocation());
            this.discard();
         }
      }
   }

   public void afterHitBlock(BlockHitResult result) {
      if (this.level() instanceof ServerLevel) {
         this.destroyNearbyBlocks(result.getLocation());
         this.causeExplode(result.getLocation());
         this.discard();
      }
   }

   private void destroyNearbyBlocks(Vec3 hitPos) {
      if ((Boolean)ExplosionConfig.EXPLOSION_DESTROY.get() && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() && this.getExplosionDestroyValue()) {
         AABB aabb = new AABB(hitPos, hitPos).inflate(5.0);
         BlockPos.betweenClosedStream(aabb).forEach(pos -> {
            float hard = this.level().getBlockState(pos).getBlock().defaultDestroyTime();
            if (hard != -1.0F && new Vec3(pos.getX(), pos.getY(), pos.getZ()).distanceTo(hitPos) < 3.0) {
               this.level().destroyBlock(pos, true);
            }
         });
      }
   }

   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel) {
         boolean locked = this.getGuideType() == 1 || !"none".equals(this.getTargetUUID());
         if ((Boolean)this.entityData.get(LOCKED) != locked) {
            this.entityData.set(LOCKED, locked);
         }
      }

      if (this.level() instanceof ServerLevel && this.isAlive() && this.getOwner() != null) {
         if (this.tickCount % 5 == 0) {
            this.updateTarget();
         }

         if (this.currentTarget != null) {
            this.correctVelocityTowards(this.currentTarget, this.getCorrectionDegreesPerTick() / 5.0);
         }
      }
   }

   protected void updateTarget() {
      if (this.getGuideType() == 1) {
         this.currentTarget = this.getTargetPos();
      } else {
         this.currentTarget = this.calculatePodAimPoint();
         if (this.currentTarget != null) {
            this.setTargetPos(this.currentTarget);
         }
      }
   }

   private Vec3 calculatePodAimPoint() {
      Entity owner = this.getOwner();
      if (owner == null) {
         return null;
      } else {
         Vec3 dir = owner.getLookAngle();
         Vec3 podPos;
         if (owner.getVehicle() instanceof VehicleEntity vehicle) {
            podPos = vehicle.getViewPos(owner, 1.0F);
            if (podPos == null) {
               podPos = owner.getEyePosition();
            }
         } else {
            podPos = owner.getEyePosition();
         }

         BlockHitResult hit = this.level().clip(new ClipContext(podPos, podPos.add(dir.scale(1024.0)), Block.COLLIDER, Fluid.NONE, owner));
         return hit.getType() == Type.MISS ? podPos.add(dir.scale(1024.0)) : hit.getLocation();
      }
   }

   protected void correctVelocityTowards(Vec3 target, double maxDegrees) {
      Vec3 cur = this.getDeltaMovement();
      if (!(cur.lengthSqr() < 1.0E-8)) {
         Vec3 curDir = cur.normalize();
         Vec3 toTarget = target.subtract(this.position()).normalize();
         double angle = Math.toDegrees(Math.acos(Mth.clamp(curDir.dot(toTarget), -1.0, 1.0)));
         if (!(angle < 0.01)) {
            double turn = Math.min(angle, maxDegrees);
            Vec3 axis = curDir.cross(toTarget);
            double len = axis.length();
            if (!(len < 1.0E-8)) {
               axis = axis.scale(1.0 / len);
               double rad = Math.toRadians(turn);
               double cos = Math.cos(rad);
               double sin = Math.sin(rad);
               Vec3 rotated = cur.scale(cos).add(axis.cross(cur).scale(sin)).add(axis.scale(axis.dot(cur) * (1.0 - cos)));
               this.setDeltaMovement(rotated);
            }
         }
      }
   }

   public ResourceLocation getModel() {
      return BasicGeoProjectileEntity.DefaultImpls.getModel(this);
   }

   public ResourceLocation getAnimation() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimation(this);
   }

   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this);
   }

   public ResourceLocation getEmissiveTexture() {
      return BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this);
   }

   public int getHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this);
   }

   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }

   public BakedModelInstance getModelInstance() {
      return BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this);
   }
}
