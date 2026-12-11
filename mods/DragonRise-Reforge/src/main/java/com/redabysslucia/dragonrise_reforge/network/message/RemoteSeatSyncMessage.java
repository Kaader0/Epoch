package com.redabysslucia.dragonrise_reforge.network.message;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.NBTTool;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RemoteSeatSyncMessage implements CustomPacketPayload {
   public static final Type<RemoteSeatSyncMessage> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "remote_seat_sync"));
   public static final StreamCodec<RegistryFriendlyByteBuf, RemoteSeatSyncMessage> STREAM_CODEC = StreamCodec.of(
      RemoteSeatSyncMessage::encode, RemoteSeatSyncMessage::decode
   );
   private final int index;

   public RemoteSeatSyncMessage(int index) {
      this.index = index;
   }

   public static void encode(RegistryFriendlyByteBuf buf, RemoteSeatSyncMessage msg) {
      buf.writeVarInt(msg.index);
   }

   public static RemoteSeatSyncMessage decode(RegistryFriendlyByteBuf buf) {
      return new RemoteSeatSyncMessage(buf.readVarInt());
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(RemoteSeatSyncMessage msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Player player = ctx.player();
         if (player != null) {
            ItemStack stack = player.getMainHandItem();
            if (stack.is((Item)ModItems.MONITOR.get())) {
               CompoundTag tag = NBTTool.getTag(stack);
               tag.putInt("DrRemoteSeat", msg.index);
               NBTTool.saveTag(stack, tag);
            }
         }
      });
   }
}
