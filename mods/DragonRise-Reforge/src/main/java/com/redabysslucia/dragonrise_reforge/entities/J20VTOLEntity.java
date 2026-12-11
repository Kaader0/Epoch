package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.redabysslucia.dragonrise_reforge.entities.utils.VariableEngineVehicle;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class J20VTOLEntity extends VariableEngineVehicle {
   public J20VTOLEntity(EntityType<J20VTOLEntity> type, Level world) {
      super(type, world);
      this.setEngineTypeList(List.of(EngineType.AIRCRAFT, EngineType.HELICOPTER));
   }

   public double getMouseSensitivity() {
      return ClientEventHandler.zoomVehicle ? 0.1 : 0.25;
   }
}
