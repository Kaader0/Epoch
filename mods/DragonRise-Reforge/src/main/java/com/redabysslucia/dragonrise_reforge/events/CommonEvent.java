package com.redabysslucia.dragonrise_reforge.events;

import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import com.redabysslucia.dragonrise_reforge.entities.projectile.GuidedBombEntity;
import com.redabysslucia.dragonrise_reforge.network.message.OwnBombMessage;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

@EventBusSubscriber(bus = Bus.GAME)
public class CommonEvent {
   private static final Logger LOGGER = Dragonrise_reforge.LOGGER;

   @SubscribeEvent
   public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         if (event.getEntity() instanceof GuidedBombEntity bomb) {
            if (bomb.getOwner() instanceof ServerPlayer sp) {
               LOGGER.info("[BombHud] server: notify player {} bomb {}", sp.getGameProfile().getName(), bomb.getUUID());
               PacketDistributor.sendToPlayer(sp, new OwnBombMessage(bomb.getUUID()), new CustomPacketPayload[0]);
            }
         }
      }
   }
}
