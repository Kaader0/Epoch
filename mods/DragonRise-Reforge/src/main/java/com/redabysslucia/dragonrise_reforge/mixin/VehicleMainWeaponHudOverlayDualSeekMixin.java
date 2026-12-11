package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VehicleMainWeaponHudOverlay.class, remap = false)
public class VehicleMainWeaponHudOverlayDualSeekMixin {
   @Redirect(method = "render", at = @At(value = "INVOKE", ordinal = 0, target = "Lcom/atsuishio/superbwarfare/data/gun/SeekWeaponInfo;getOnlyLockEntity()Z"))
   private boolean dragonrise$dualSeekGroundUi(SeekWeaponInfo info) {
      return info.getOnlyLockEntity() && info.getOnlyLockBlock() ? ClientEventHandler.nearestEntityVehicle != null : info.getOnlyLockEntity();
   }

   @Redirect(method = "render", at = @At(value = "INVOKE", ordinal = 0, target = "Lcom/atsuishio/superbwarfare/data/gun/SeekWeaponInfo;getOnlyLockBlock()Z"))
   private boolean dragonrise$showEntityFramesForDualSeek(SeekWeaponInfo info) {
      return info.getOnlyLockEntity() && info.getOnlyLockBlock() ? false : info.getOnlyLockBlock();
   }
}
