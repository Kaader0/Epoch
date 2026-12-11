package com.redabysslucia.dragonrise_reforge.client.event;

import com.atsuishio.superbwarfare.api.event.ClientVehicleFireEvent;
import com.redabysslucia.dragonrise_reforge.entities.Spg9Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "dragonrise_reforge", value = Dist.CLIENT)
public class VehicleFireAnimationHandler {
   @SubscribeEvent
   public static void onVehicleFire(ClientVehicleFireEvent event) {
      if (event.getVehicle() instanceof Spg9Entity spg9) {
         spg9.playFireAnimation();
      }
   }
}
