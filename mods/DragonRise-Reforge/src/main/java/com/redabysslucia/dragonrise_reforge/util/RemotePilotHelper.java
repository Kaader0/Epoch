package com.redabysslucia.dragonrise_reforge.util;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class RemotePilotHelper {
   private static final Map<UUID, RemotePilotHelper.Cached> CACHE = new HashMap<>();

   private RemotePilotHelper() {
   }

   public static ShuangweixieEntity remoteAircraft(Player player) {
      if (player == null) {
         return null;
      } else {
         long tick = player.level().getGameTime();
         RemotePilotHelper.Cached cached = CACHE.get(player.getUUID());
         if (cached != null && cached.tick() == tick && cached.level() == player.level()) {
            return cached.aircraft();
         } else {
            ShuangweixieEntity found = resolve(player);
            CACHE.put(player.getUUID(), new RemotePilotHelper.Cached(tick, player.level(), found));
            return found;
         }
      }
   }

   private static ShuangweixieEntity resolve(Player player) {
      ItemStack stack = player.getMainHandItem();
      if (!stack.is((Item)ModItems.MONITOR.get())) {
         return null;
      } else {
         CompoundTag tag = NBTTool.getTag(stack);
         if (tag != null && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
            return EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) instanceof ShuangweixieEntity aircraft ? aircraft : null;
         } else {
            return null;
         }
      }
   }

   public static void discard(Entity entity) {
      if (entity != null) {
         entity.discard();
      }
   }

   public static Entity riddenVehicle(Entity entity) {
      return entity == null ? null : entity.getVehicle();
   }

   public static boolean monitorPointsAt(Entity drone, ItemStack stack) {
      if (drone != null && stack != null && !stack.isEmpty()) {
         CompoundTag tag = NBTTool.getTag(stack);
         if (tag == null) {
            return false;
         } else {
            String linked = tag.getString("LinkedDrone");
            return !linked.isEmpty() && linked.equals(drone.getStringUUID());
         }
      } else {
         return false;
      }
   }

   public static boolean holdsInOffhand(Player player, Item item) {
      return player != null && player.getOffhandItem().is(item);
   }

   public static void playSoundForController(
      Level level, Entity vehicle, Player except, Entity entity, SoundEvent sound, SoundSource source, float volume, float pitch
   ) {
      if (level != null && sound != null) {
         ShuangweixieEntity controller = controllerShip(vehicle);
         if (controller != null) {
            Player pilot = controller.getController();
            if (pilot != null && pilot.distanceTo(vehicle) > 16.0F) {
               level.playSound(null, pilot.getX(), pilot.getY(), pilot.getZ(), sound, source, volume, pitch);
               return;
            }
         }

         level.playSound(except, entity, sound, source, volume, pitch);
      }
   }

   private static ShuangweixieEntity controllerShip(Entity entity) {
      return entity instanceof ShuangweixieEntity aircraft ? aircraft : null;
   }

   public static Entity vehicleOrRemoteAircraft(Entity entity) {
      Entity ridden = entity.getVehicle();
      if (ridden != null) {
         return ridden;
      } else {
         return entity instanceof Player player ? remoteAircraft(player) : null;
      }
   }

   public static ShuangweixieEntity activeRemoteMonitor(Player player) {
      return remoteAircraft(player);
   }

   public static int remoteSeat(Player player) {
      ShuangweixieEntity aircraft = remoteAircraft(player);
      return aircraft == null ? -1 : aircraft.dr$remoteSeat(player);
   }

   public static boolean isRemoteControlledVehicle(Entity entity, Entity shooter) {
      return entity != null && shooter instanceof Player player ? remoteAircraft(player) == entity : false;
   }

   private record Cached(long tick, Level level, ShuangweixieEntity aircraft) {
   }
}
