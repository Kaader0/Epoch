package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.redabysslucia.dragonrise_reforge.entities.utils.VariableEngineVehicle;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class IkFightcatEntity extends VariableEngineVehicle {
   public IkFightcatEntity(EntityType<IkFightcatEntity> type, Level world) {
      super(type, world);
      this.setEngineTypeList(List.of(EngineType.AIRCRAFT, EngineType.HELICOPTER));
   }

   @Override
   protected boolean noGravityAndLiftInAircraftMode() {
      return true;
   }

   @Override
   protected boolean cancelFakeNoseDropInAircraftMode() {
      return true;
   }

   @Override
   protected boolean forceGearEnabled() {
      return true;
   }

   @Override
   protected boolean swapGearAnimations() {
      return true;
   }
}
