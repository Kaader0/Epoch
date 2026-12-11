package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class CV90Entity extends VehicleEntity {
   public CV90Entity(EntityType<CV90Entity> type, Level world) {
      super(type, world);
   }

   public boolean countMissile(VehicleEntity vehicle, int ammo) {
      GunData gunData = vehicle.getGunData("Missile");
      return gunData == null ? false : gunData.ammo.get() < ammo;
   }
}
