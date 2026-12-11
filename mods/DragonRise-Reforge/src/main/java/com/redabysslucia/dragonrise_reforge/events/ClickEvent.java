package com.redabysslucia.dragonrise_reforge.events;

import com.redabysslucia.dragonrise_reforge.entities.utils.VariableEngineVehicle;
import com.redabysslucia.dragonrise_reforge.init.ModKeyMappings;
import com.redabysslucia.dragonrise_reforge.network.EngineChangeModeMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(bus = Bus.GAME, value = Dist.CLIENT)
public class ClickEvent {
   @SubscribeEvent
   public static void onKeyPressed(Key event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null) {
         if (!player.isSpectator()) {
            int key = event.getKey();
            if (key >= 0) {
               if (event.getAction() == 1
                  && player.getVehicle() instanceof VariableEngineVehicle entity
                  && ModKeyMappings.ENGINE_CHANGE_MODE_TOGGLE.isPressed()) {
                  PacketDistributor.sendToServer(new EngineChangeModeMessage(), new CustomPacketPayload[0]);
               }
            }
         }
      }
   }
}
