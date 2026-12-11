package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ClientEventHandler.class, remap = false)
public class ClientEventHandlerRemoteGunShootMixin {
   @Redirect(
      method = "handleVehicleGunShoot",
      require = 0,
      at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/client/player/LocalPlayer;getVehicle()Lnet/minecraft/world/entity/Entity;")
   )
   private Entity dragonrise$vehicleOrRemoteAircraft(LocalPlayer self) {
      return RemotePilotHelper.vehicleOrRemoteAircraft(self);
   }
}
