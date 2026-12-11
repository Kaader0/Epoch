package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.CustomExplosion.Builder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AAshellEntity extends FastThrowableProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(ControllerRegistrar data) {
   }

   public AAshellEntity(EntityType<? extends AAshellEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.setExplosionDamage(80.0F);
      this.setExplosionRadius(15.0F);
   }

   @NotNull
   protected Item getDefaultItem() {
      return (Item)ModItems.SMALL_SHELL_AA.get();
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      if (this.getOwner() == null || this.getOwner().getVehicle() == null || entity != this.getOwner().getVehicle()) {
         if (this.level() instanceof ServerLevel) {
            DamageHandler.doDamage(
               entity, ModDamageTypes.causeProjectileHitDamage(this.level().registryAccess(), this, this.getOwner()), this.getExplosionDamageValue()
            );
            if (entity instanceof LivingEntity) {
               entity.invulnerableTime = 0;
            }

            if (this.tickCount > 0) {
               this.causeExplode(result.getLocation(), true);
            }

            this.discard();
         }
      }
   }

   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      BlockPos resultPos = blockHitResult.getBlockPos();
      BlockState state = this.level().getBlockState(resultPos);
      if (this.level() instanceof ServerLevel) {
         float hardness = this.level().getBlockState(resultPos).getBlock().defaultDestroyTime();
         if (hardness != -1.0F && (Boolean)ExplosionConfig.EXPLOSION_DESTROY.get() && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()) {
            boolean destroy = Math.random() < Mth.clamp(1.0F - hardness / 50.0F, 0.1, 1.0);
            if (destroy) {
               this.level().destroyBlock(resultPos, true);
            }
         }
      }

      if (state.getBlock() instanceof BellBlock bell) {
         bell.attemptToRing(this.level(), resultPos, blockHitResult.getDirection());
      }

      if (this.level() instanceof ServerLevel) {
         this.causeExplode(blockHitResult.getLocation(), false);
      }

      this.discard();
   }

   private void causeExplode(Vec3 vec3, boolean hitEntity) {
      new Builder(this)
         .attacker(this.getOwner())
         .damage(this.getExplosionDamageValue() * 1.25F)
         .radius(this.getExplosionRadiusValue())
         .position(vec3)
         .withParticleType(ParticleTool.particleTypeForRadius(this.getExplosionRadiusValue()))
         .destroyBlock(!hitEntity)
         .explode();
   }

   public void tick() {
      super.tick();
      if (this.getOwner() != null && this.distanceToSqr(this.getOwner()) > 1048576.0) {
         if (this.level() instanceof ServerLevel) {
            this.causeExplode(this.position());
         }

         this.discard();
      }

      if (this.level() instanceof ServerLevel) {
         double radius = 8.0;

         for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(radius))) {
            if (entity != this && entity != this.getOwner() && !entity.onGround()) {
               this.causeExplode(this.position());
               this.discard();
               break;
            }
         }
      }
   }

   public boolean isFastMoving() {
      return false;
   }

   public boolean forceLoadChunk() {
      return true;
   }
}
