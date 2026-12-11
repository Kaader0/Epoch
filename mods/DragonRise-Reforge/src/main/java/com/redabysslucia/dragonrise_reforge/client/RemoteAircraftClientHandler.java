package com.redabysslucia.dragonrise_reforge.client;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.network.message.send.SwitchVehicleWeaponMessage;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.network.PacketDistributor;

public class RemoteAircraftClientHandler {
   private static long lastRollLogMs;

   public static ShuangweixieEntity controlledAircraft() {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && mc.level != null) {
         ItemStack stack = player.getMainHandItem();
         if (!stack.is((Item)ModItems.MONITOR.get())) {
            return null;
         } else {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag != null && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               return EntityFindUtil.findDrone(mc.level, tag.getString("LinkedDrone")) instanceof ShuangweixieEntity aircraft ? aircraft : null;
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   @SubscribeEvent
   public static void onMouseButton(Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.screen != null) {
         com.atsuishio.superbwarfare.event.ClientEventHandler.holdFireVehicle = false;
      } else {
         ShuangweixieEntity aircraft = controlledAircraft();
         if (aircraft == null) {
            com.atsuishio.superbwarfare.event.ClientEventHandler.holdFireVehicle = false;
         } else if (event.getButton() == 0) {
            event.setCanceled(true);
            com.atsuishio.superbwarfare.event.ClientEventHandler.holdFireVehicle = event.getAction() != 0;
         }
      }
   }

   @SubscribeEvent
   public static void onMouseScroll(MouseScrollingEvent event) {
      ShuangweixieEntity aircraft = controlledAircraft();
      if (aircraft != null) {
         double delta = event.getScrollDeltaY();
         if (delta != 0.0) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && aircraft.getSeatIndex(player) >= 0 && aircraft.hasWeapon(aircraft.getSeatIndex(player))) {
               PacketDistributor.sendToServer(new SwitchVehicleWeaponMessage(aircraft.getSeatIndex(player), -delta, true), new CustomPacketPayload[0]);
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onComputeCameraAngles(ComputeCameraAngles event) {
      ShuangweixieEntity aircraft = controlledAircraft();
      if (aircraft != null) {
         com.atsuishio.superbwarfare.event.ClientEventHandler.cameraRoll = aircraft.getRoll((float)event.getPartialTick());
         long now = System.currentTimeMillis();
         if (now - lastRollLogMs > 500L) {
            lastRollLogMs = now;
            Dragonrise_reforge.LOGGER
               .info(
                  "[DR-CAM] aircraftRoll={} cameraRoll={} pitch={} partialTick={}",
                  new Object[]{aircraft.getRoll(), com.atsuishio.superbwarfare.event.ClientEventHandler.cameraRoll, aircraft.getXRot(), event.getPartialTick()}
               );
         }
      }
   }
}
