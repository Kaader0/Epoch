package com.redabysslucia.dragonrise_reforge.network.message;

import com.redabysslucia.dragonrise_reforge.events.ClientEvent;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class OwnBombMessage implements CustomPacketPayload {
   public static final Type<OwnBombMessage> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "own_bomb"));
   public static final StreamCodec<RegistryFriendlyByteBuf, OwnBombMessage> STREAM_CODEC = StreamCodec.of(OwnBombMessage::encode, OwnBombMessage::decode);
   private final UUID bombUuid;

   public OwnBombMessage(UUID bombUuid) {
      this.bombUuid = bombUuid;
   }

   public static void encode(RegistryFriendlyByteBuf buf, OwnBombMessage msg) {
      buf.writeUUID(msg.bombUuid);
   }

   public static OwnBombMessage decode(RegistryFriendlyByteBuf buf) {
      return new OwnBombMessage(buf.readUUID());
   }

   public UUID bombUuid() {
      return this.bombUuid;
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(OwnBombMessage msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> ClientEvent.onOwnBombMessage(msg.bombUuid));
   }
}
