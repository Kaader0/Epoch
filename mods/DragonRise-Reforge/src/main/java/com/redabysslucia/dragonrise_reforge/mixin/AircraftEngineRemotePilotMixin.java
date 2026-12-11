package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.NBTTool;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(VehicleEngineUtils.class)
public class AircraftEngineRemotePilotMixin {
   @Redirect(
      method = "aircraftEngine",
      at = @At(value = "INVOKE", ordinal = 0, target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;getPassengers()Ljava/util/List;")
   )
   private static List<Entity> dr$remotePilotAsPassengers(VehicleEntity vehicle) {
      List<Entity> passengers = vehicle.getPassengers();
      if (!passengers.isEmpty()) {
         return passengers;
      } else {
         Player pilot = dr$remotePilot(vehicle);
         return pilot == null ? passengers : List.of(pilot);
      }
   }

   @Redirect(
      method = "aircraftEngine",
      at = @At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;getFirstPassenger()Lnet/minecraft/world/entity/Entity;"
      )
   )
   private static Entity dr$remotePilotAsFirstPassenger(VehicleEntity vehicle) {
      Entity real = vehicle.getFirstPassenger();
      return (Entity)(real != null ? real : dr$remotePilot(vehicle));
   }

   private static Player dr$remotePilot(VehicleEntity vehicle) {
      if (vehicle instanceof DroneEntity drone) {
         Player pilot = drone.getController();
         if (pilot == null) {
            return null;
         } else {
            ItemStack stack = pilot.getMainHandItem();
            if (!stack.is((Item)ModItems.MONITOR.get())) {
               return null;
            } else {
               CompoundTag tag = NBTTool.getTag(stack);
               return tag.getBoolean("Using") && tag.getBoolean("Linked") ? pilot : null;
            }
         }
      } else {
         return null;
      }
   }
}
