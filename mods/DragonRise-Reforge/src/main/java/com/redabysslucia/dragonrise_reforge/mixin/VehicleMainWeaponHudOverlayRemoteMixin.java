package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(VehicleMainWeaponHudOverlay.class)
public class VehicleMainWeaponHudOverlayRemoteMixin {
   private static Entity dragonrise$vehicleOrRemoteAircraft(Entity self) {
      Entity ridden = self.getVehicle();
      if (ridden != null) {
         return ridden;
      } else {
         if (self instanceof Player player) {
            ShuangweixieEntity aircraft = RemotePilotHelper.remoteAircraft(player);
            if (aircraft != null) {
               return aircraft;
            }
         }

         return null;
      }
   }

   @Redirect(
      method = "render(Lcom/atsuishio/superbwarfare/client/overlay/RenderContext;)V",
      require = 0,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getVehicle()Lnet/minecraft/world/entity/Entity;")
   )
   private Entity dragonrise$renderDispatcher(LocalPlayer self) {
      return dragonrise$vehicleOrRemoteAircraft(self);
   }

   @Redirect(
      method = "onVehicleMainWeaponHudOverlayClientTick(Lnet/neoforged/neoforge/client/event/ClientTickEvent$Post;)V",
      require = 0,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getVehicle()Lnet/minecraft/world/entity/Entity;")
   )
   private Entity dragonrise$tickDispatcher(LocalPlayer self) {
      return dragonrise$vehicleOrRemoteAircraft(self);
   }
}
