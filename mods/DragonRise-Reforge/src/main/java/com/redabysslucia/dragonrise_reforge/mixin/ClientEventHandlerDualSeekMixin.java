package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ClientEventHandler.class, remap = false)
public class ClientEventHandlerDualSeekMixin {
   @Redirect(method = "vehicleWeaponSeeking", at = @At(value = "INVOKE", target = "Lcom/atsuishio/superbwarfare/data/gun/SeekWeaponInfo;getOnlyLockBlock()Z"))
   private boolean dragonrise$dualModeSeek(SeekWeaponInfo info) {
      return info.getOnlyLockEntity() && info.getOnlyLockBlock() ? ClientEventHandler.nearestEntityVehicle == null : info.getOnlyLockBlock();
   }
}
