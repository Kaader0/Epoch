package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.redabysslucia.dragonrise_reforge.entities.utils.DragonriseVehicleBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class JAS39EEntity extends DragonriseVehicleBase {
   public JAS39EEntity(EntityType<JAS39EEntity> type, Level world) {
      super(type, world);
   }

   public double getMouseSensitivity() {
      return ClientEventHandler.zoomVehicle ? 0.1 : 0.25;
   }
}
