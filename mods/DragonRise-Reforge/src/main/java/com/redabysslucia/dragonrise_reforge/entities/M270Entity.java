package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class M270Entity extends VehicleEntity {
   public M270Entity(EntityType<M270Entity> type, Level world) {
      super(type, world);
   }

   private boolean isAngleRestricted() {
      float turretYaw = this.getTurretYRot();
      float turretPitch = this.getTurretXRot();
      return Mth.abs(turretYaw) <= 50.0F && -turretPitch < 30.0F;
   }

   public boolean canShoot(LivingEntity living) {
      return this.isAngleRestricted() ? false : super.canShoot(living);
   }

   public void vehicleShoot(LivingEntity living, UUID uuid, Vec3 targetPos) {
      if (this.isAngleRestricted()) {
         if (living instanceof Player player) {
            player.displayClientMessage(Component.translatable("message.dragonrise_reforge.m270_angle_restricted"), true);
         }
      } else {
         super.vehicleShoot(living, uuid, targetPos);
      }
   }
}
