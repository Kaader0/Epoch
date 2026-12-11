package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.weapon.AircraftHud;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AircraftHud.class, remap = false)
public class AircraftHudMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void dragonrise$skipBombScope(
      VehicleEntity vehicle, Player player, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight, CallbackInfo ci
   ) {
      if (ClientEventHandler.zoomVehicle) {
         GunData data = vehicle.getGunData(player);
         if (data != null) {
            if ("@AirBomb".equals(data.get(GunProp.CROSSHAIR))) {
               if (data.get(GunProp.PROJECTILE) instanceof ProjectileInfo info && info.getItemId().startsWith("dragonrise_reforge:")) {
                  ci.cancel();
               }
            }
         }
      }
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void dragonrise$rearSeatWeaponName(
      VehicleEntity vehicle, Player player, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight, CallbackInfo ci
   ) {
      if (player != vehicle.getFirstPassenger()) {
         if (player.getVehicle() == vehicle) {
            if ("dragonrise_reforge".equals(EntityType.getKey(vehicle.getType()).getNamespace())) {
               if (!ClientEventHandler.isNacelleCam(player)) {
                  GunData data = vehicle.getGunData(player);
                  if (data != null) {
                     PoseStack pose = guiGraphics.pose();
                     pose.pushPose();
                     pose.translate(screenWidth / 2.0, screenHeight / 2.0 + 50.0, 0.0);
                     pose.scale(0.75F, 0.75F, 1.0F);
                     VehicleMainWeaponHudOverlay.renderWeaponInfoThirdAir(guiGraphics, vehicle, player, data, Minecraft.getInstance().font);
                     pose.popPose();
                  }
               }
            }
         }
      }
   }
}
