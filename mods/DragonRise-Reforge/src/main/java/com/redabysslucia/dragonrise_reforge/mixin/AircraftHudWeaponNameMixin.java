package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.weapon.AircraftHud;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = AircraftHud.class, remap = false)
public class AircraftHudWeaponNameMixin {
   @Redirect(
      method = "render",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/overlay/VehicleMainWeaponHudOverlay;renderWeaponInfoThirdAir(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;Lnet/minecraft/world/entity/player/Player;Lcom/atsuishio/superbwarfare/data/gun/GunData;Lnet/minecraft/client/gui/Font;)V"
      )
   )
   private void dragonrise$skipWeaponNameForRemotePilot(GuiGraphics guiGraphics, VehicleEntity vehicle, Player player, GunData gunData, Font font) {
      if (!RemotePilotHelper.isRemoteControlledVehicle(vehicle, player)) {
         VehicleMainWeaponHudOverlay.renderWeaponInfoThirdAir(guiGraphics, vehicle, player, gunData, font);
      }
   }
}
