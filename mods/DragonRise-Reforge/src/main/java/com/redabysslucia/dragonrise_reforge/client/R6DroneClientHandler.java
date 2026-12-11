package com.redabysslucia.dragonrise_reforge.client;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.client.sound.R6DroneLoopSoundInstance;
import com.redabysslucia.dragonrise_reforge.entities.special.R6DroneEntity;
import com.redabysslucia.dragonrise_reforge.network.message.R6DroneControlMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "dragonrise_reforge", bus = Bus.GAME, value = Dist.CLIENT)
public class R6DroneClientHandler {
   private static short lastKeys = -1;
   private static R6DroneLoopSoundInstance playingLoop;
   private static boolean attackHeld;

   @SubscribeEvent
   public static void onMouseButton(Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         if (mc.screen != null) {
            attackHeld = false;
         } else {
            ItemStack stack = mc.player.getMainHandItem();
            if (stack.is((Item)ModItems.MONITOR.get())) {
               CompoundTag tag = NBTTool.getTag(stack);
               if (tag != null && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
                  if (R6DroneClientLookup.findDrone(mc.level, tag.getString("LinkedDrone")) != null) {
                     if (event.getButton() == 0) {
                        attackHeld = event.getAction() != 0;
                        event.setCanceled(true);
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && mc.level != null) {
         ItemStack stack = player.getMainHandItem();
         if (!stack.is((Item)ModItems.MONITOR.get())) {
            lastKeys = -1;
            stopLoop(mc);
         } else {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag != null && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               R6DroneEntity drone = R6DroneClientLookup.findDrone(mc.level, tag.getString("LinkedDrone"));
               if (drone == null) {
                  lastKeys = -1;
                  stopLoop(mc);
               } else {
                  short keys = 0;
                  if (ModKeyMappings.MOVE_LEFT.isDown()) {
                     keys = (short)(keys | 1);
                  }

                  if (ModKeyMappings.MOVE_RIGHT.isDown()) {
                     keys = (short)(keys | 2);
                  }

                  if (ModKeyMappings.MOVE_FORWARD.isDown()) {
                     keys = (short)(keys | 4);
                  }

                  if (ModKeyMappings.MOVE_BACKWARD.isDown()) {
                     keys = (short)(keys | 8);
                  }

                  if (ModKeyMappings.MOVE_SPACE.isDown()) {
                     keys = (short)(keys | 16);
                  }

                  if (attackHeld) {
                     keys = (short)(keys | 32);
                  }

                  if (ModKeyMappings.MOVE_CTRL.isDown()) {
                     keys = (short)(keys | 256);
                  }

                  if (keys != lastKeys) {
                     lastKeys = keys;
                     PacketDistributor.sendToServer(new R6DroneControlMessage(keys), new CustomPacketPayload[0]);
                  }

                  boolean moving = (keys & 15) != 0;
                  boolean sprinting = (keys & 256) != 0;
                  updateLoop(mc, drone, moving, sprinting);
               }
            } else {
               lastKeys = -1;
               stopLoop(mc);
            }
         }
      } else {
         stopLoop(mc);
      }
   }

   private static void updateLoop(Minecraft mc, R6DroneEntity drone, boolean moving, boolean sprinting) {
      SoundManager sm = mc.getSoundManager();
      if (!moving) {
         stopLoop(mc);
      } else {
         if (!sprinting || playingLoop != null && playingLoop.isFast()) {
            if (!sprinting && (playingLoop == null || playingLoop.isFast())) {
               stopLoop(mc);
               playingLoop = new R6DroneLoopSoundInstance(drone, mc, false);
               sm.play(playingLoop);
            }
         } else {
            stopLoop(mc);
            playingLoop = new R6DroneLoopSoundInstance(drone, mc, true);
            sm.play(playingLoop);
         }
      }
   }

   private static void stopLoop(Minecraft mc) {
      if (playingLoop != null) {
         mc.getSoundManager().stop(playingLoop);
         playingLoop = null;
      }
   }
}
