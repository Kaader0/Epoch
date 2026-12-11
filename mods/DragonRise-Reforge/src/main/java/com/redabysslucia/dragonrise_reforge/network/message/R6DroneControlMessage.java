package com.redabysslucia.dragonrise_reforge.network.message;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.special.R6DroneEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class R6DroneControlMessage implements CustomPacketPayload {
   public static final Type<R6DroneControlMessage> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "r6_drone_control"));
   public static final StreamCodec<RegistryFriendlyByteBuf, R6DroneControlMessage> STREAM_CODEC = StreamCodec.of(
      R6DroneControlMessage::encode, R6DroneControlMessage::decode
   );
   private final short keys;

   public R6DroneControlMessage(short keys) {
      this.keys = keys;
   }

   public static void encode(RegistryFriendlyByteBuf buf, R6DroneControlMessage msg) {
      buf.writeShort(msg.keys);
   }

   public static R6DroneControlMessage decode(RegistryFriendlyByteBuf buf) {
      return new R6DroneControlMessage(buf.readShort());
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(R6DroneControlMessage msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (ctx.player() instanceof ServerPlayer player) {
            ItemStack stack = player.getMainHandItem();
            if (stack.is((Item)ModItems.MONITOR.get())) {
               CompoundTag tag = NBTTool.getTag(stack);
               if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
                  String linked = tag.getString("LinkedDrone");
                  R6DroneEntity drone = R6DroneEntity.findServerDrone(player.serverLevel(), linked);
                  if (drone != null) {
                     drone.processInput(msg.keys);
                  }
               }
            }
         }
      });
   }
}
