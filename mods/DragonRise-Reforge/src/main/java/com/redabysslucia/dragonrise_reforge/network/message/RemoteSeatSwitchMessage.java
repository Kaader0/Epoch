package com.redabysslucia.dragonrise_reforge.network.message;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class RemoteSeatSwitchMessage implements CustomPacketPayload {
   public static final Type<RemoteSeatSwitchMessage> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "remote_seat_switch"));
   public static final StreamCodec<RegistryFriendlyByteBuf, RemoteSeatSwitchMessage> STREAM_CODEC = StreamCodec.of(
      RemoteSeatSwitchMessage::encode, RemoteSeatSwitchMessage::decode
   );
   private final int index;

   public RemoteSeatSwitchMessage(int index) {
      this.index = index;
   }

   public static void encode(RegistryFriendlyByteBuf buf, RemoteSeatSwitchMessage msg) {
      buf.writeVarInt(msg.index);
   }

   public static RemoteSeatSwitchMessage decode(RegistryFriendlyByteBuf buf) {
      return new RemoteSeatSwitchMessage(buf.readVarInt());
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(RemoteSeatSwitchMessage msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (ctx.player() instanceof ServerPlayer player) {
            ItemStack stack = player.getMainHandItem();
            if (stack.is((Item)ModItems.MONITOR.get())) {
               CompoundTag tag = NBTTool.getTag(stack);
               if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
                  if (EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) instanceof ShuangweixieEntity aircraft) {
                     int authoritative = aircraft.dr$switchRemoteSeat(player, msg.index);
                     PacketDistributor.sendToPlayer(player, new RemoteSeatSyncMessage(authoritative), new CustomPacketPayload[0]);
                  }
               }
            }
         }
      });
   }
}
