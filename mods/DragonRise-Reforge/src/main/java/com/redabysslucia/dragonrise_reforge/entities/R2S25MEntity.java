package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.utils.GeoBasedParticleUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class R2S25MEntity extends VehicleEntity {
   public R2S25MEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public void tick() {
      super.tick();
      if (this.tickCount % 1 == 0 && this.hasPlayerOperator()) {
         GeoBasedParticleUtil.spawnParticlesFromManualPosition(this, -27.0, 25.0, 47.0);
      }
   }

   private boolean hasPlayerOperator() {
      return !this.getPassengers().isEmpty() ? this.getPassengers().get(0) instanceof Player : false;
   }
}
