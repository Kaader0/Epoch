package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.event.ClickEventHandler;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.redabysslucia.dragonrise_reforge.client.RemoteAircraftClientHandler;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClickEventHandler.class, remap = false)
public class ClickEventHandlerRemoteFireMixin {
   @Inject(method = "handleWeaponFirePress", at = @At("HEAD"), cancellable = true)
   private void dragonrise$remoteFireInsteadOfDroneCommand(Player player, ItemStack stack, CallbackInfo ci) {
      ShuangweixieEntity aircraft = RemotePilotHelper.activeRemoteMonitor(player);
      if (aircraft != null) {
         if (!RemotePilotHelper.holdsInOffhand(player, (Item)ModItems.ARTILLERY_INDICATOR.get())) {
            ClientEventHandler.holdFireVehicle = true;
            ci.cancel();
         }
      }
   }

   @Inject(method = "handleWeaponFireRelease", at = @At("HEAD"))
   private void dragonrise$remoteFireRelease(CallbackInfo ci) {
      if (RemoteAircraftClientHandler.controlledAircraft() != null) {
         ClientEventHandler.holdFireVehicle = false;
      }
   }
}
