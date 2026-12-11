package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.network.message.send.SwitchVehicleWeaponMessage;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import com.redabysslucia.dragonrise_reforge.network.message.RemoteSeatSwitchMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftRemoteSeatMixin {
   @Inject(method = "handleKeybinds()V", at = @At("HEAD"), cancellable = true)
   private void dragonrise$remoteSeatSwitch(CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get())) {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               if (EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) instanceof ShuangweixieEntity aircraft) {
                  int index = -1;

                  for (int seat = 0; seat < 9; seat++) {
                     if (mc.options.keyHotbarSlots[seat].consumeClick()) {
                        index = seat;
                        break;
                     }
                  }

                  if (index >= 0) {
                     ci.cancel();
                     if (ModKeyMappings.CHANGE_SEAT.isDown()) {
                        if (index < Math.max(1, aircraft.getMaxPassengers())) {
                           PacketDistributor.sendToServer(new RemoteSeatSwitchMessage(index), new CustomPacketPayload[0]);
                        }
                     } else {
                        int seatx = aircraft.getSeatIndex(player);
                        if (seatx >= 0 && aircraft.hasWeapon(seatx)) {
                           PacketDistributor.sendToServer(new SwitchVehicleWeaponMessage(seatx, index, false), new CustomPacketPayload[0]);
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
