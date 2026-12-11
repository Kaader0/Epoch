package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.DestroyableProjectile;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SoundTool;
import com.atsuishio.superbwarfare.tools.CustomExplosion.Builder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NukerBombEntity extends DestroyableProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(ControllerRegistrar data) {
   }

   public NukerBombEntity(EntityType<? extends NukerBombEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.setExplosionRadius(300.0F);
      this.setExplosionDamage(20000.0F);
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      return source.getDirectEntity() instanceof NukerBombEntity nuke && nuke.getOwner() == this.getOwner() ? false : super.hurt(source, amount);
   }

   @NotNull
   protected Item getDefaultItem() {
      return (Item)ModItems.MEDIUM_AERIAL_BOMB.get();
   }

   public void onHitBlock(@NotNull BlockHitResult hit) {
      super.onHitBlock(hit);
      if (this.level() instanceof ServerLevel serverLevel) {
         this.causeNuclearExplosion(serverLevel);
      }

      this.discard();
   }

   public void tick() {
      super.tick();
      if (this.tickCount > 600 || (Float)this.entityData.get(HEALTH) <= 0.0F) {
         if (this.level() instanceof ServerLevel serverLevel) {
            this.causeNuclearExplosion(serverLevel);
         }

         this.discard();
      }
   }

   private void causeNuclearExplosion(ServerLevel serverLevel) {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      Vec3 pos = this.position();
      BlockPos center = BlockPos.containing(x, y, z);
      new Builder(this)
         .damageSource(ModDamageTypes.causeCustomExplosionDamage(serverLevel.registryAccess(), this, this.getOwner()))
         .damage(this.getExplosionDamageValue() * 2.0F)
         .radius(this.getExplosionRadiusValue())
         .position(pos)
         .withParticleType(null)
         .keepBlock()
         .explode();
      if ((Boolean)ExplosionConfig.EXPLOSION_DESTROY.get()) {
         serverLevel.explode(this.getOwner(), x, y, z, 30.0F, ExplosionInteraction.BLOCK);
         Mod.queueServerWork(2, () -> serverLevel.explode(this.getOwner(), x + 25.0, y, z, 20.0F, ExplosionInteraction.BLOCK));
         Mod.queueServerWork(3, () -> serverLevel.explode(this.getOwner(), x - 25.0, y, z, 20.0F, ExplosionInteraction.BLOCK));
         Mod.queueServerWork(4, () -> serverLevel.explode(this.getOwner(), x, y, z + 25.0, 20.0F, ExplosionInteraction.BLOCK));
         Mod.queueServerWork(5, () -> serverLevel.explode(this.getOwner(), x, y, z - 25.0, 20.0F, ExplosionInteraction.BLOCK));
      }

      this.createCrater(serverLevel, center, 50);
      if ((Boolean)ExplosionConfig.EXPLOSION_DESTROY.get()) {
         for (int wave = 0; wave < 8; wave++) {
            int inner = 50 + wave * 20;
            int outer = 80 + wave * 20;
            Mod.queueServerWork(35 + wave * 8, () -> this.destroyBlocksInRing(serverLevel, center, inner, outer));
         }
      }

      this.spawnNuclearExplosionParticles(serverLevel, x, y, z);
      this.applyRadiation(serverLevel, x, y, z, 150);
   }

   private void applyRadiation(ServerLevel level, double x, double y, double z, int radius) {
      this.applyRadiationEffects(level, x, y, z, radius, 1200, 3);

      for (int i = 0; i < 30; i++) {
         int tick = i;
         Mod.queueServerWork(
            i * 20,
            () -> {
               int currentRadius = radius - tick * 3;
               int intensity = Math.max(0, 2 - tick / 10);
               if (currentRadius > 30) {
                  this.applyRadiationEffects(level, x, y, z, currentRadius, 400, intensity);
                  if (tick % 2 == 0) {
                     ParticleTool.sendParticle(
                        level, ParticleTypes.HAPPY_VILLAGER, x, y + 2.0, z, 50, currentRadius * 0.7, 3.0, currentRadius * 0.7, 0.01, true
                     );
                     ParticleTool.sendParticle(
                        level, ParticleTypes.SPORE_BLOSSOM_AIR, x, y + 30.0, z, 30, currentRadius * 0.5, 20.0, currentRadius * 0.5, 0.005, true
                     );
                  }
               }
            }
         );
      }
   }

   private void applyRadiationEffects(ServerLevel level, double x, double y, double z, int radius, int duration, int amplifier) {
      AABB area = new AABB(x - radius, y - radius / 2, z - radius, x + radius, y + radius, z + radius);

      for (Entity entity : level.getEntities(null, area)) {
         if (entity instanceof LivingEntity living && entity != this.getOwner()) {
            double distance = entity.distanceToSqr(x, y, z);
            double maxDistSq = radius * radius;
            if (distance < maxDistSq) {
               float intensity = 1.0F - (float)(distance / maxDistSq);
               int effectDuration = (int)(duration * intensity);
               int effectAmplifier = (int)(amplifier * intensity);
               living.addEffect(new MobEffectInstance(MobEffects.WITHER, effectDuration, effectAmplifier, false, true));
               living.addEffect(new MobEffectInstance(MobEffects.POISON, effectDuration, effectAmplifier, false, true));
               living.addEffect(new MobEffectInstance(MobEffects.HUNGER, effectDuration * 2, effectAmplifier + 1, false, true));
               living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, effectDuration, effectAmplifier, false, true));
               living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, effectDuration / 2, effectAmplifier, false, true));
               if (intensity > 0.5F) {
                  living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, false, true));
               }
            }
         }
      }
   }

   private void createCrater(ServerLevel level, BlockPos center, int radius) {
      int minY = -radius;
      int maxY = radius / 2;

      for (int layer = 0; layer <= maxY - minY; layer++) {
         int dy = minY + layer;
         int delay = layer / 3;
         Mod.queueServerWork(delay, () -> this.createCraterLayer(level, center, radius, dy));
      }
   }

   private void createCraterLayer(ServerLevel level, BlockPos center, int radius, int dy) {
      int blocksProcessed = 0;
      int maxBlocksPerLayer = 3000;
      double yRatio = (double)Math.abs(dy) / radius;
      int horizontalRadius = (int)(radius * Math.sqrt(1.0 - yRatio * yRatio));
      if (horizontalRadius > 0) {
         for (int dx = -horizontalRadius; dx <= horizontalRadius && blocksProcessed < maxBlocksPerLayer; dx++) {
            for (int dz = -horizontalRadius; dz <= horizontalRadius && blocksProcessed < maxBlocksPerLayer; dz++) {
               double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (distance <= radius) {
                  BlockPos pos = center.offset(dx, dy, dz);
                  if (!level.getBlockState(pos).isAir() && level.getBlockState(pos).getDestroySpeed(level, pos) >= 0.0F) {
                     blocksProcessed++;
                     double distRatio = distance / radius;
                     if (distRatio < 0.5) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                     } else if (distRatio < 0.75) {
                        if (level.random.nextFloat() < 0.8F) {
                           level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        } else if (dy >= 0) {
                           level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 2);
                        }
                     } else {
                        float destroyChance = 0.5F - (float)(distRatio - 0.75) * 2.0F;
                        if (level.random.nextFloat() < destroyChance) {
                           level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        } else if (dy >= 0 && level.random.nextFloat() < 0.4F) {
                           level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 2);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void destroyBlocksInRing(ServerLevel level, BlockPos center, int innerRadius, int outerRadius) {
      int minY = -innerRadius / 4;
      int maxY = innerRadius / 3;
      int taskId = 0;

      for (int quadrant = 0; quadrant < 4; quadrant++) {
         for (int layer = minY; layer <= maxY; layer++) {
            int q = quadrant;
            int dy = layer;
            Mod.queueServerWork(taskId++, () -> this.destroyRingQuadrant(level, center, innerRadius, outerRadius, dy, q));
         }
      }
   }

   private void destroyRingQuadrant(ServerLevel level, BlockPos center, int innerRadius, int outerRadius, int dy, int quadrant) {
      int dxStart;
      int dxEnd;
      int dzStart;
      int dzEnd;
      switch (quadrant) {
         case 0:
            dxStart = 0;
            dxEnd = outerRadius;
            dzStart = 0;
            dzEnd = outerRadius;
            break;
         case 1:
            dxStart = -outerRadius;
            dxEnd = 0;
            dzStart = 0;
            dzEnd = outerRadius;
            break;
         case 2:
            dxStart = -outerRadius;
            dxEnd = 0;
            dzStart = -outerRadius;
            dzEnd = 0;
            break;
         default:
            dxStart = 0;
            dxEnd = outerRadius;
            dzStart = -outerRadius;
            dzEnd = 0;
      }

      for (int dx = dxStart; dx <= dxEnd; dx++) {
         for (int dz = dzStart; dz <= dzEnd; dz++) {
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance >= innerRadius && distance <= outerRadius) {
               BlockPos pos = center.offset(dx, dy, dz);
               if (!level.getBlockState(pos).isAir() && level.getBlockState(pos).getDestroySpeed(level, pos) >= 0.0F) {
                  float distRatio = (float)(distance - innerRadius) / (outerRadius - innerRadius);
                  float chance = 0.85F - distRatio * 0.5F;
                  if (level.random.nextFloat() < chance) {
                     level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                  } else if (dy >= 0 && level.random.nextFloat() < 0.35F) {
                     level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 2);
                  }
               }
            }
         }
      }
   }

   private void spawnNuclearExplosionParticles(ServerLevel level, double x, double y, double z) {
      SoundTool.playDistantSound(level, (SoundEvent)ModSounds.HUGE_EXPLOSION_CLOSE.get(), new Vec3(x, y, z), 32.0F, 1.0F, null);
      SoundTool.playDistantSound(level, (SoundEvent)ModSounds.HUGE_EXPLOSION_FAR.get(), new Vec3(x, y, z), 96.0F, 1.0F, null);
      SoundTool.playDistantSound(level, (SoundEvent)ModSounds.HUGE_EXPLOSION_VERY_FAR.get(), new Vec3(x, y, z), 600.0F, 1.0F, null);
      ShakeClientMessage.sendToNearbyPlayers(level, x, y, z, 1500.0, 100.0, 80.0);

      for (int i = 1; i <= 5; i++) {
         int delay = i * 40;
         float intensity = 60 - i * 10;
         Mod.queueServerWork(delay, () -> ShakeClientMessage.sendToNearbyPlayers(level, x, y, z, 1200.0, intensity, 30.0));
      }

      ParticleTool.sendParticle(level, ParticleTypes.FLASH, x, y + 10.0, z, 1500, 40.0, 40.0, 40.0, 1.0, true);
      ParticleTool.sendParticle(level, ParticleTypes.EXPLOSION, x, y + 15.0, z, 500, 25.0, 25.0, 25.0, 1.0, true);
      ParticleTool.sendParticle(level, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), x, y + 10.0, z, 5000, 0.0, 0.0, 0.0, 6.0, true);

      for (int i = 0; i < 1000; i++) {
         Vec3 v = new Vec3(1.0, 0.0, 0.0).yRot(i * 0.00628F);
         ParticleTool.sendParticle(level, new CustomCloudOption(1.0F, 1.0F, 1.0F, 200, 25.0F, 0.0F, false, false), x, y + 8.0, z, 0, v.x, v.y, v.z, 200.0, true);
         ParticleTool.sendParticle(
            level, new CustomCloudOption(1.0F, 1.0F, 0.95F, 180, 20.0F, 0.0F, false, false), x, y + 4.0, z, 0, v.x, v.y, v.z, 220.0, true
         );
      }

      for (int w = 0; w < 150; w++) {
         final int wave = w;
         Mod.queueServerWork(
            wave * 2,
            () -> {
               for (int ix = 0; ix < 500; ix++) {
                  float angle = ix * 0.01257F;
                  Vec3 v = new Vec3(1.0, 0.0, 0.0).yRot(angle);
                  ParticleTool.sendParticle(
                     level, new CustomCloudOption(1.0F, 1.0F, 0.95F, 250, 30.0F, 0.0F, false, false), x, y + 15.0, z, 0, v.x, v.y, v.z, 60 + wave * 5, true
                  );
                  ParticleTool.sendParticle(
                     level, new CustomCloudOption(0.95F, 0.9F, 0.85F, 280, 25.0F, 0.0F, false, false), x, y + 8.0, z, 0, v.x, v.y, v.z, 55.0 + wave * 4.5, true
                  );
                  ParticleTool.sendParticle(
                     level, new CustomCloudOption(0.85F, 0.8F, 0.75F, 300, 20.0F, 0.0F, false, false), x, y + 2.0, z, 0, v.x, v.y, v.z, 50 + wave * 4, true
                  );
               }

               ParticleTool.sendParticle(
                  level,
                  new CustomCloudOption(0.8F, 0.75F, 0.7F, 350, 35.0F, 0.0F, false, false),
                  x,
                  y + 20.0,
                  z,
                  250,
                  10.0 + wave * 1.5,
                  15.0,
                  10.0 + wave * 1.5,
                  0.03,
                  true
               );
               ParticleTool.sendParticle(
                  level,
                  new CustomCloudOption(0.7F, 0.65F, 0.6F, 400, 18.0F, 0.0F, false, false),
                  x,
                  y + 1.0,
                  z,
                  150,
                  12 + wave * 2,
                  2.0,
                  12 + wave * 2,
                  0.025,
                  true
               );
            }
         );
      }

      for (int i = 0; i < 600; i++) {
         int tick = i;
         Mod.queueServerWork(
            i,
            () -> {
               if (tick < 150) {
                  float progress = tick / 150.0F;
                  float brightness = 1.0F - progress * 0.4F;
                  float height = tick * 1.5F;
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(brightness, brightness * 0.7F, brightness * 0.2F, 350, 16.0F, 0.0F, true, true),
                     x,
                     y + height,
                     z,
                     150,
                     10.0F - progress * 4.0F,
                     4.0,
                     10.0F - progress * 4.0F,
                     0.025,
                     true
                  );
                  ParticleTool.sendParticle(level, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), x, y + height * 0.8, z, 200, 0.0, 0.0, 0.0, 2.5, true);
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(1.0F, 0.5F, 0.1F, 300, 14.0F, 0.0F, true, true),
                     x,
                     y + height * 0.9,
                     z,
                     100,
                     8.0F - progress * 3.0F,
                     3.0,
                     8.0F - progress * 3.0F,
                     0.02,
                     true
                  );
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(0.45F, 0.4F, 0.35F, 450, 18.0F, 0.0F, true, true),
                     x,
                     y + height * 0.6,
                     z,
                     90,
                     6.0F + progress * 4.0F,
                     2.0,
                     6.0F + progress * 4.0F,
                     0.015,
                     true
                  );
               }

               if (tick >= 80 && tick < 400) {
                  int k = tick - 80;
                  float capHeight = 150.0F + Math.min(k * 0.3F, 50.0F);
                  float fireIntensity = Math.max(0.0F, 1.0F - k / 400.0F);
                  if (tick < 300) {
                     ParticleTool.sendParticle(
                        level,
                        new CustomCloudOption(fireIntensity, fireIntensity * 0.6F, fireIntensity * 0.15F, 400, 20.0F, 0.0F, true, true),
                        x,
                        y + capHeight,
                        z,
                        50 + k / 4,
                        5.0 + k * 0.08,
                        6.0 + k * 0.05,
                        5.0 + k * 0.08,
                        0.008,
                        true
                     );
                     if (tick < 200) {
                        ParticleTool.sendParticle(
                           level, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), x, y + capHeight, z, 100, 0.0, 0.0, 0.0, 2.0, true
                        );
                     }
                  }

                  float orangeLevel = Math.max(0.25F, 0.95F - k / 500.0F);
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(orangeLevel, orangeLevel * 0.45F, 0.08F, 450, 18.0F, 0.0F, true, true),
                     x,
                     y + capHeight - 12.0,
                     z,
                     40 + k / 4,
                     6.0 + k * 0.1,
                     5.0 + k * 0.04,
                     6.0 + k * 0.1,
                     0.007,
                     true
                  );
                  float smokeAlpha = Math.max(0.15F, 0.5F - k / 800.0F);
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(smokeAlpha + 0.1F, smokeAlpha, smokeAlpha - 0.05F, 550, 24.0F, 0.0F, true, true),
                     x,
                     y + capHeight + 15.0,
                     z,
                     35 + k / 4,
                     8.0 + k * 0.15,
                     8.0 + k * 0.08,
                     8.0 + k * 0.15,
                     0.006,
                     true
                  );
               }

               if (tick >= 50 && tick < 350) {
                  int stemTick = tick - 50;
                  float stemFire = Math.max(0.0F, 1.0F - stemTick / 200.0F);
                  if (tick < 200) {
                     ParticleTool.sendParticle(
                        level,
                        new CustomCloudOption(stemFire, stemFire * 0.5F, 0.1F, 350, 12.0F, 0.0F, true, true),
                        x,
                        y + 70.0,
                        z,
                        60,
                        8.0,
                        40.0,
                        8.0,
                        0.005,
                        true
                     );
                  }

                  ParticleTool.sendParticle(
                     level, new CustomCloudOption(0.5F, 0.45F, 0.4F, 500, 14.0F, 0.0F, true, true), x, y + 70.0, z, 55, 8.0, 50.0, 8.0, 0.004, true
                  );
               }

               if (tick < 200) {
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(0.6F, 0.55F, 0.5F, 400, 8.0F, 0.0F, false, false),
                     x,
                     y + 1.0,
                     z,
                     8 + tick / 3,
                     tick * 0.8,
                     0.5,
                     tick * 0.8,
                     3.0E-4 * tick,
                     true
                  );
               }

               if (tick % 8 == 0 && tick < 120) {
                  ParticleTool.sendParticle(level, ParticleTypes.EXPLOSION, x, y + tick * 1.2, z, 60, 15.0, 10.0, 15.0, 1.0, true);
                  ParticleTool.sendParticle(level, (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), x, y + tick, z, 600, 0.0, 0.0, 0.0, 4.5, true);
                  ParticleTool.sendParticle(level, ParticleTypes.FLASH, x, y + tick, z, 40, 10.0, 8.0, 10.0, 1.0, true);
               }

               if (tick >= 200) {
                  if (tick % 3 == 0) {
                     ParticleTool.sendParticle(
                        level, new CustomCloudOption(0.55F, 0.5F, 0.45F, 550, 10.0F, 0.0F, false, false), x, y + 180.0, z, 40, 60.0, 50.0, 60.0, 0.002, true
                     );
                  }

                  if (tick % 4 == 0) {
                     ParticleTool.sendParticle(
                        level, new CustomCloudOption(0.6F, 0.55F, 0.5F, 500, 6.0F, 0.0F, false, false), x, y + 4.0, z, 30, 50.0, 1.0, 50.0, 0.004, true
                     );
                  }
               }

               if (tick >= 150 && tick < 550) {
                  float glowFade = 1.0F - (tick - 150) / 500.0F;
                  float capY = 180.0F;
                  if (glowFade > 0.15F) {
                     ParticleTool.sendParticle(
                        level,
                        new CustomCloudOption(glowFade * 0.8F, glowFade * 0.4F, 0.08F, 600, 26.0F, 0.0F, true, true),
                        x,
                        y + capY,
                        z,
                        25,
                        40.0,
                        25.0,
                        40.0,
                        0.003,
                        true
                     );
                  }

                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(0.45F * glowFade, 0.4F * glowFade, 0.35F * glowFade, 650, 28.0F, 0.0F, true, true),
                     x,
                     y + capY + 10.0,
                     z,
                     22,
                     45.0,
                     28.0,
                     45.0,
                     0.003,
                     true
                  );
               }
            }
         );
      }

      for (int i = 0; i < 200; i++) {
         int tick = i;
         Mod.queueServerWork(
            600 + i * 2,
            () -> {
               float fade = 1.0F - tick / 250.0F;
               ParticleTool.sendParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 50.0 + tick / 3, z, 30, 25.0, 60.0, 25.0, 0.008, true);
               if (tick % 4 == 0 && tick < 100) {
                  ParticleTool.sendParticle(level, ParticleTypes.LAVA, x, y + 1.0, z, 20, 35.0, 0.5, 35.0, 0.02, true);
                  ParticleTool.sendParticle(level, ParticleTypes.FLAME, x, y + 2.0, z, 15, 30.0, 1.5, 30.0, 0.025, true);
               }

               if (tick < 80) {
                  float redGlow = 0.5F - tick / 200.0F;
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(redGlow, redGlow * 0.3F, 0.05F, 400, 20.0F, 0.0F, false, false),
                     x,
                     y + 120.0,
                     z,
                     50,
                     80.0,
                     30.0,
                     80.0,
                     0.001,
                     true
                  );
               }

               if (tick >= 100) {
                  ParticleTool.sendParticle(
                     level,
                     new CustomCloudOption(0.4F * fade, 0.35F * fade, 0.3F * fade, 500, 15.0F, 0.0F, true, true),
                     x,
                     y + 100.0,
                     z,
                     15,
                     50.0,
                     40.0,
                     50.0,
                     0.002,
                     true
                  );
               }
            }
         );
      }
   }

   @NotNull
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.SHELL_FLY.get();
   }

   public float getVolume() {
      return 1.0F;
   }
}
