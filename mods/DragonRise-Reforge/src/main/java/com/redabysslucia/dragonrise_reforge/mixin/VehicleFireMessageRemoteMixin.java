package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.network.message.send.VehicleFireMessage;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VehicleFireMessage.class, remap = false)
public class VehicleFireMessageRemoteMixin {
   @Redirect(
      method = "handler",
      require = 0,
      at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/server/level/ServerPlayer;getVehicle()Lnet/minecraft/world/entity/Entity;")
   )
   private Entity dragonrise$vehicleOrRemoteAircraft(ServerPlayer self) {
      return RemotePilotHelper.vehicleOrRemoteAircraft(self);
   }
}
