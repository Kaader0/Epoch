package com.redabysslucia.dragonrise_reforge.entities.special;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class CyborgTankEntity extends VehicleEntity {
   public CyborgTankEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public float getTurretMaxHealth() {
      return 420.0F;
   }

   public float getWheelMaxHealth() {
      return 150.0F;
   }

   public float getEngineMaxHealth() {
      return 150.0F;
   }

   public Matrix4d getGunTransform(float partialTicks) {
      Matrix4d transformT = this.getVehicleTransform(partialTicks);
      Matrix4d transform = new Matrix4d();
      Vec3 pos = this.getPassengerWeaponStationPosition();
      Vector4d worldPosition = this.transformPosition(transform, pos.x, pos.y, pos.z);
      transformT.translate(worldPosition.x, worldPosition.y, worldPosition.z);
      transformT.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, this.getGunYRotO(), this.getGunYRot())));
      return transformT;
   }

   public Matrix4d getPassengerWeaponStationBarrelTransform(float partialTicks) {
      Matrix4d transformG = this.getGunTransform(partialTicks);
      Matrix4d transform = new Matrix4d();
      Vec3 pos = this.getPassengerWeaponStationBarrelPosition();
      Vector4d worldPosition = this.transformPosition(transform, pos.x, pos.y, pos.z);
      transformG.translate(worldPosition.x, worldPosition.y, worldPosition.z);
      float a = this.getGunYRot(partialTicks);
      float r = (Mth.abs(a) - 90.0F) / 90.0F;
      float r2;
      if (Mth.abs(a) <= 90.0F) {
         r2 = a / 90.0F;
      } else if (a < 0.0F) {
         r2 = -(180.0F + a) / 90.0F;
      } else {
         r2 = (180.0F - a) / 90.0F;
      }

      float x = Mth.lerp(partialTicks, this.getGunXRotO(), this.getGunXRot());
      float xV = Mth.lerp(partialTicks, this.xRotO, this.getXRot());
      float z = Mth.lerp(partialTicks, this.getPrevRoll(), this.getRoll());
      transformG.rotate(Axis.XP.rotationDegrees(x + r * xV + r2 * z));
      return transformG;
   }

   public void adjustWeaponControllerAngle() {
      float ySpeed = this.getPassengerWeaponYSpeed();
      float xSpeed = this.getPassengerWeaponXSpeed();
      Entity entity = this.getNthEntity(this.getPassengerWeaponStationControllerIndex());
      float diffY = 0.0F;
      float diffX = 0.0F;
      if (entity instanceof Player) {
         float gunAngle = -Mth.wrapDegrees(entity.getYHeadRot() - this.getYRot());
         diffY = Mth.wrapDegrees(gunAngle - this.getGunYRot());
         diffX = Mth.wrapDegrees(entity.getXRot() - this.getGunXRot());
         this.turretTurnSound(diffX, diffY, 0.95F);
      }

      this.setGunXRot(this.getGunXRot() + Mth.clamp(0.95F * diffX, -xSpeed, xSpeed));
      this.setGunYRot(this.getGunYRot() + Mth.clamp(0.9F * diffY, -ySpeed, ySpeed));
   }
}
