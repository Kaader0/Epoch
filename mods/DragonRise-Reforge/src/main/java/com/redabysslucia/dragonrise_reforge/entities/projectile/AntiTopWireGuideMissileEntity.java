package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.entity.projectile.BasicGeoProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AntiTopWireGuideMissileEntity extends WireGuideMissileEntity implements BasicGeoProjectileEntity {
   public AntiTopWireGuideMissileEntity(EntityType<? extends AntiTopWireGuideMissileEntity> type, Level level) {
      super(type, level);
   }

   public Item getDefaultItem() {
      return (Item)ModItems.MEDIUM_ANTI_GROUND_MISSILE.get();
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount > 5) {
         this.checkTopAttack();
      }
   }

   private void spawnTopAttackParticles(Vec3 pos) {
      ServerLevel serverLevel = (ServerLevel)this.level();

      for (int i = 0; i < 25; i++) {
         double theta = Math.random() * Math.toRadians(20.0);
         double phi = Math.random() * 2.0 * Math.PI;
         double dx = Math.sin(theta) * Math.cos(phi);
         double dy = Math.cos(theta);
         double dz = Math.sin(theta) * Math.sin(phi);
         double speed = 0.8 + Math.random() * 1.2;
         serverLevel.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 0, dx * speed, -dy * speed, dz * speed, 0.1);
      }

      for (int i = 0; i < 15; i++) {
         double theta = Math.random() * Math.toRadians(20.0);
         double phi = Math.random() * 2.0 * Math.PI;
         double dx = Math.sin(theta) * Math.cos(phi);
         double dy = Math.cos(theta);
         double dz = Math.sin(theta) * Math.sin(phi);
         double speed = 0.3 + Math.random() * 0.6;
         serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y, pos.z, 0, dx * speed, -dy * speed * 0.5, dz * speed, 0.02);
      }
   }

   private float getDamageAmount() {
      try {
         Field field = FastThrowableProjectile.class.getDeclaredField("damageValue");
         field.setAccessible(true);
         return field.getFloat(this);
      } catch (Exception var2) {
         return 400.0F;
      }
   }

   private void checkTopAttack() {
      Vec3 pos = this.position();
      AABB searchBox = new AABB(pos.x - 2.0, pos.y - 2.0, pos.z - 2.0, pos.x + 2.0, pos.y, pos.z + 2.0);
      List<Entity> entities = this.level().getEntities(this, searchBox, entityx -> entityx instanceof VehicleEntity);
      UUID launcherUUID = super.getLauncherVehicleUUID();

      for (Entity entity : entities) {
         if (entity instanceof VehicleEntity vehicleEntity && (launcherUUID == null || !launcherUUID.equals(entity.getUUID()))) {
            this.spawnTopAttackParticles(pos);
            float damage = this.getDamageAmount();
            if (this.getOwner() instanceof LivingEntity livingOwner) {
               vehicleEntity.hurt(this.damageSources().mobProjectile(this, livingOwner), damage);
            } else {
               vehicleEntity.hurt(this.damageSources().generic(), damage);
            }

            this.causeExplode(pos);
            this.discard();
            return;
         }
      }
   }

   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.ROCKET_FLY.get();
   }

   public float getVolume() {
      return 0.4F;
   }

   public float getMaxHealth() {
      return 20.0F;
   }

   public ResourceLocation getModel() {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "projectile/anti_top_wire_guide_missile");
   }

   public ResourceLocation getAnimation() {
      return null;
   }

   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return null;
   }

   public ResourceLocation getEmissiveTexture() {
      return null;
   }

   public int getHiddenTicks() {
      return 0;
   }

   public int getFlareHiddenTicks() {
      return 3;
   }
}
