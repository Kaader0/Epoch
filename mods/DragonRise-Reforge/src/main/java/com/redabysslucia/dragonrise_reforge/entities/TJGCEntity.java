package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SeekTool.Builder;
import com.redabysslucia.dragonrise_reforge.entities.utils.VariableEngineVehicle;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TJGCEntity extends VariableEngineVehicle {
   private static final Set<String> MISSILE_RACK_WEAPONS = Set.of("Rocket", "BigRocket", "AAMissile", "ATMissile", "BigATMissile");

   public TJGCEntity(EntityType<TJGCEntity> type, Level world) {
      super(type, world);
      this.setEngineTypeList(List.of(EngineType.AIRCRAFT, EngineType.HELICOPTER));
   }

   @Override
   protected String gearRetractAnimation(String prefix) {
      return prefix + ".bay_off";
   }

   @Override
   protected String gearExtendAnimation(String prefix) {
      return prefix + ".bay_on";
   }

   @Override
   protected boolean isMissileRackDeployed() {
      for (Entity passenger : this.getPassengers()) {
         int seatIndex = this.getSeatIndex(passenger);
         if (seatIndex >= 0) {
            String weaponName = this.getGunName(seatIndex);
            if (weaponName != null && MISSILE_RACK_WEAPONS.contains(weaponName)) {
               return true;
            }
         }
      }

      return false;
   }

   public void hitBlock(Vec3 pos, GunData gunData, Entity shooter) {
      if (this.level() instanceof ServerLevel serverLevel) {
         if (gunData.compute().getExplosionRadius() > 0.0) {
            this.findNearEntity(pos, gunData, shooter);
            ParticleTool.sendParticle(serverLevel, ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 24, 0.0, 0.0, 0.0, 0.2, true);
            ParticleTool.sendParticle(serverLevel, ParticleTypes.LAVA, pos.x, pos.y, pos.z, 8, 0.0, 0.0, 0.0, 0.4, true);
         } else {
            ParticleTool.sendParticle(serverLevel, ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 4, 0.0, 0.0, 0.0, 0.05, true);
            ParticleTool.sendParticle(serverLevel, ParticleTypes.LAVA, pos.x, pos.y, pos.z, 2, 0.0, 0.0, 0.0, 0.15, true);
         }
      }
   }

   public void hitEntity(Vec3 pos, GunData gunData, Entity shooter) {
      if (this.level() instanceof ServerLevel serverLevel) {
         if (gunData.compute().getExplosionRadius() > 0.0) {
            this.findNearEntity(pos, gunData, shooter);
            ParticleTool.sendParticle(serverLevel, ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 24, 0.0, 0.0, 0.0, 0.2, true);
            ParticleTool.sendParticle(serverLevel, ParticleTypes.LAVA, pos.x, pos.y, pos.z, 8, 0.0, 0.0, 0.0, 0.4, true);
         } else {
            ParticleTool.sendParticle(serverLevel, ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 4, 0.0, 0.0, 0.0, 0.05, true);
            ParticleTool.sendParticle(serverLevel, ParticleTypes.LAVA, pos.x, pos.y, pos.z, 2, 0.0, 0.0, 0.0, 0.15, true);
         }
      }
   }

   public void findNearEntity(Vec3 vec, GunData gunData, Entity shooter) {
      double aoeDamage = gunData.compute().getExplosionDamage();
      double range = gunData.compute().getExplosionRadius();
      if (this.level() instanceof ServerLevel serverLevel) {
         for (Entity e : new Builder(this).withinRange(vec, range).notItsVehicle().baseFilter().smokeFilter().noVehicle().differentTeam().build()) {
            double dis = vec.distanceTo(e.getEyePosition());

            for (float i = 0.0F; i < dis; i += 0.2F) {
               Vec3 toVec = vec.vectorTo(e.getEyePosition()).normalize();
               Vec3 pos = vec.add(toVec.scale(i));
               ParticleTool.sendParticle(serverLevel, ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true);
            }

            ParticleTool.sendParticle(serverLevel, ParticleTypes.LAVA, e.getX(), e.getEyeY(), e.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true);
            float damage = (float)(aoeDamage - Mth.clamp(dis / range, 0.0, 0.75) * aoeDamage);
            DamageHandler.doDamage(e, ModDamageTypes.causeLaserDamage(this.level().registryAccess(), this, shooter), damage);
            if (shooter instanceof ServerPlayer player) {
               Holder<SoundEvent> holder = Holder.direct((SoundEvent)ModSounds.INDICATION.get());
               player.connection
                  .send(
                     new ClientboundSoundPacket(
                        holder, SoundSource.PLAYERS, player.getX(), player.getY(), player.getZ(), 1.0F, 1.0F, player.level().random.nextLong()
                     )
                  );
            }
         }
      }
   }

   public float getWheelMaxHealth() {
      return 100.0F;
   }

   public float getEngineMaxHealth() {
      return 150.0F;
   }

   @OnlyIn(Dist.CLIENT)
   public Component firstPersonAmmoComponent(GunData data, Player player) {
      String name = data.compute().getName();
      return name != null && !name.isBlank() ? Component.translatable(name, new Object[]{(int)(25.0 + data.heat.get()) + " °C"}) : Component.empty();
   }

   public boolean shouldShowMissileOn(VehicleEntity vehicle, int... missileWeaponIndices) {
      for (Entity passenger : vehicle.getPassengers()) {
         int seatIndex = vehicle.getSeatIndex(passenger);
         if (seatIndex >= 0) {
            int currentWeaponIndex = vehicle.getSelectedWeapon(seatIndex);
            boolean matches = false;

            for (int index : missileWeaponIndices) {
               if (currentWeaponIndex == index) {
                  matches = true;
                  break;
               }
            }

            if (matches) {
               GunData gunData = vehicle.getGunData(seatIndex);
               if (gunData != null && (gunData.ammo.get() > 0 || gunData.backupAmmoCount.get() > 0)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public double getMouseSensitivity() {
      return ClientEventHandler.zoomVehicle ? 0.1 : 0.25;
   }
}
