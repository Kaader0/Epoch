package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientEventHandler.class, remap = false)
public class ClientEventHandlerRadarLowAltLockMixin {
   private static final Set<String> RADAR_MISSILES = Set.of(
      "dragonrise_reforge:aim120", "dragonrise_reforge:pl_12", "dragonrise_reforge:pl_15", "dragonrise_reforge:r_77"
   );
   private static final double MIN_LOCK_HEIGHT = 25.0;

   @Inject(method = "vehicleWeaponSeeking", at = @At("RETURN"))
   private void dragonrise$filterLowAltRadarTarget(Player player, CallbackInfo ci) {
      Entity candidate = ClientEventHandler.nearestEntityVehicle;
      if (candidate != null) {
         if (player != null && player.getVehicle() != null) {
            if (player.getVehicle() instanceof VehicleEntity vehicle) {
               GunData data = vehicle.getGunData(player);
               if (data != null) {
                  if (data.get(GunProp.PROJECTILE) instanceof ProjectileInfo info) {
                     if (RADAR_MISSILES.contains(info.getItemId())) {
                        ClientLevel level = Minecraft.getInstance().level;
                        if (level != null) {
                           int surfaceY = level.getHeight(Types.WORLD_SURFACE, candidate.blockPosition().getX(), candidate.blockPosition().getZ());
                           double heightAboveGround = candidate.getY() - surfaceY;
                           if (heightAboveGround < 25.0) {
                              ClientEventHandler.nearestEntityVehicle = null;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
