package com.rhythm.dragon_vehicle_deployer.event;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import org.slf4j.Logger;

@EventBusSubscriber(modid = "dragonrise_reforge", bus = Bus.GAME)
public class PlayerLoginHandler {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static Class<?> vehicleEntityClass = null;
   private static boolean classLookupDone = false;

   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         if (serverPlayer.level() instanceof ServerLevel serverLevel) {
            String var11 = serverPlayer.getStringUUID();
            if (!classLookupDone) {
               classLookupDone = true;

               try {
                  vehicleEntityClass = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
               } catch (ClassNotFoundException var9) {
                  LOGGER.warn("SuperbWarfare VehicleEntity class not found, vehicle cleanup on login disabled");
               }
            }

            if (vehicleEntityClass != null) {
               List<Entity> toRemove = new ArrayList<>();

               for (Entity entity : serverLevel.getAllEntities()) {
                  if (entity.isAlive() && vehicleEntityClass.isInstance(entity)) {
                     CompoundTag tag = new CompoundTag();
                     entity.saveWithoutId(tag);
                     String lastDriver = tag.getString("LastDriver");
                     if (var11.equals(lastDriver)) {
                        toRemove.add(entity);
                     }
                  }
               }

               for (Entity entityx : toRemove) {
                  LOGGER.info(
                     "Removing vehicle {} (type={}) owned by player {} on login",
                     new Object[]{entityx.getStringUUID(), entityx.getType().builtInRegistryHolder().key().location(), serverPlayer.getName().getString()}
                  );
                  entityx.discard();
               }
            }
         }
      }
   }
}
