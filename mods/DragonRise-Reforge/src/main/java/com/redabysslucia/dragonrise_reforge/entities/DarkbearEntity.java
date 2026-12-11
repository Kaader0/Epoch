package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class DarkbearEntity extends VehicleEntity {
   public DarkbearEntity(EntityType<DarkbearEntity> type, Level world) {
      super(type, world);
   }

   public Vec3 getShootPos(String weaponName, float ticks) {
      if ("subcannon".equals(weaponName)) {
         GunData data = this.getGunData(weaponName);
         if (data != null) {
            return this.getSubcannonWorldPos(data.firePosition(), ticks);
         }
      }

      return super.getShootPos(weaponName, ticks);
   }

   public Vec3 getShootPos(Entity entity, float ticks) {
      if (entity != null && "subcannon".equals(this.getGunName(this.getSeatIndex(entity)))) {
         GunData data = this.getGunData(this.getSeatIndex(entity));
         if (data != null) {
            return this.getSubcannonWorldPos(data.firePosition(), ticks);
         }
      }

      return super.getShootPos(entity, ticks);
   }

   public Vec3 getShootPosForHud(Entity entity, float ticks) {
      if (entity != null && "subcannon".equals(this.getGunName(this.getSeatIndex(entity)))) {
         GunData data = this.getGunData(this.getSeatIndex(entity));
         if (data != null) {
            Vec3 pos = data.firePositionForHud();
            if (pos == null) {
               pos = data.firePosition();
            }

            return this.getSubcannonWorldPos(pos, ticks);
         }
      }

      return super.getShootPosForHud(entity, ticks);
   }

   private Vec3 getSubcannonWorldPos(Vec3 localPos, float ticks) {
      Matrix4d transform = new Matrix4d(this.getTurretTransform(ticks));
      float pitch = Mth.lerp(ticks, this.getTurretXRotO(), this.getTurretXRot());
      transform.rotate(Axis.XP.rotationDegrees(pitch));
      Vector4d worldPos = this.transformPosition(transform, localPos.x, localPos.y, localPos.z);
      return new Vec3(worldPos.x, worldPos.y, worldPos.z);
   }
}
