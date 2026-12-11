package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.network.message.send.VehicleMovementMessage;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VehicleMovementMessage.class)
public class VehicleMovementMessageSeatOneOnlyMixin {
   @Inject(method = "handler(Lnet/neoforged/neoforge/network/handling/IPayloadContext;)V", at = @At("HEAD"), cancellable = true, require = 0)
   private void dragonrise$onlySeatOneDrives(IPayloadContext ctx, CallbackInfo ci) {
      if (ctx.player() instanceof ServerPlayer sender) {
         if (RemotePilotHelper.riddenVehicle(sender) == null) {
            if (RemotePilotHelper.remoteSeat(sender) > 0) {
               ci.cancel();
            }
         }
      }
   }
}
