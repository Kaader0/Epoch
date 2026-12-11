package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.DestroyableProjectile;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AirBomb500kgEntity extends DestroyableProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private int explosionTimer = -1;
   private static final int EXPLOSION_DELAY = 40;

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(ControllerRegistrar data) {
   }

   public AirBomb500kgEntity(EntityType<? extends AirBomb500kgEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.setExplosionRadius(20.0F);
      this.setExplosionDamage(800.0F);
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      return source.getDirectEntity() instanceof AirBomb500kgEntity bombEntity && bombEntity.getOwner() == this.getOwner() ? false : super.hurt(source, amount);
   }

   @NotNull
   protected Item getDefaultItem() {
      return (Item)ModItems.MEDIUM_AERIAL_BOMB.get();
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      if (entity != this.getOwner() && (this.getOwner() == null || entity != this.getOwner().getVehicle()) && !(entity instanceof AirBomb500kgEntity)) {
         if (this.level() instanceof ServerLevel) {
            if ((Boolean)ExplosionConfig.EXPLOSION_DESTROY.get() && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()) {
               AABB aabb = new AABB(result.getLocation(), result.getLocation()).inflate(5.0);
               BlockPos.betweenClosedStream(aabb).forEach(pos -> {
                  float hard = this.level().getBlockState(pos).getBlock().defaultDestroyTime();
                  if (hard != -1.0F && new Vec3(pos.getX(), pos.getY(), pos.getZ()).distanceTo(result.getLocation()) < 3.0) {
                     this.level().destroyBlock(pos, true);
                  }
               });
            }

            this.startExplosionTimer();
         }
      }
   }

   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      if (this.level() instanceof ServerLevel) {
         if ((Boolean)ExplosionConfig.EXPLOSION_DESTROY.get() && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()) {
            AABB aabb = new AABB(blockHitResult.getLocation(), blockHitResult.getLocation()).inflate(5.0);
            BlockPos.betweenClosedStream(aabb).forEach(pos -> {
               float hard = this.level().getBlockState(pos).getBlock().defaultDestroyTime();
               if (hard != -1.0F && new Vec3(pos.getX(), pos.getY(), pos.getZ()).distanceTo(blockHitResult.getLocation()) < 3.0) {
                  this.level().destroyBlock(pos, true);
               }
            });
         }

         this.startExplosionTimer();
      }
   }

   private void startExplosionTimer() {
      if (this.explosionTimer == -1) {
         this.explosionTimer = 40;
         if (this.level() instanceof ServerLevel var1) {
            ;
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.explosionTimer > 0) {
         this.explosionTimer--;
         if (this.explosionTimer <= 0) {
            if (this.level() instanceof ServerLevel) {
               this.causeExplode(this.position());
            }

            this.discard();
            return;
         }
      }

      if (this.explosionTimer == -1) {
         float customFriction = 0.99F;
         Vec3 vec3 = this.getDeltaMovement();
         this.setDeltaMovement(vec3.scale(1.0F / customFriction));
      } else {
         this.setDeltaMovement(0.0, 0.0, 0.0);
      }
   }

   @NotNull
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.SHELL_FLY.get();
   }

   public float getVolume() {
      return 0.7F;
   }

   public float getMaxHealth() {
      return 50.0F;
   }
}
