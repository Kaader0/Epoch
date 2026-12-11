package com.redabysslucia.dragonrise_reforge.network;

import com.redabysslucia.dragonrise_reforge.entities.utils.VariableEngineVehicle;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class EngineChangeModeMessage implements CustomPacketPayload {
   public static final Type<EngineChangeModeMessage> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "engine_change_mode"));
   public static final StreamCodec<RegistryFriendlyByteBuf, EngineChangeModeMessage> STREAM_CODEC = StreamCodec.of(
      (buf, msg) -> {}, buf -> new EngineChangeModeMessage()
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(EngineChangeModeMessage msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Player player = ctx.player();
         if (player != null) {
            if (player.getVehicle() instanceof VariableEngineVehicle vtol) {
               vtol.toggleChangeMode();
            }
         }
      });
   }
}
