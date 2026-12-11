package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.client.overlay.weapon.AircraftHud;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AircraftHud.class)
public class AircraftHudRemotePilotMixin {
   @Redirect(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;getFirstPassenger()Lnet/minecraft/world/entity/Entity;"
      )
   )
   private Entity dragonrise$remotePilotAsFirstPassenger(VehicleEntity vehicle) {
      Entity real = vehicle.getFirstPassenger();
      if (real != null) {
         return real;
      } else {
         Player player = Minecraft.getInstance().player;
         return player != null && vehicle.getSeatIndex(player) >= 0 ? player : null;
      }
   }
}
