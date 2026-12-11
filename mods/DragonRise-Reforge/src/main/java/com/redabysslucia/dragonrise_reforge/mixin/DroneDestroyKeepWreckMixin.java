package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = DroneEntity.class, remap = false)
public class DroneDestroyKeepWreckMixin {
   @Redirect(
      method = "destroy()V",
      require = 0,
      at = @At(value = "INVOKE", remap = true, target = "Lcom/atsuishio/superbwarfare/entity/vehicle/DroneEntity;discard()V")
   )
   private void dragonrise$keepWreck(DroneEntity self) {
      if (self instanceof ShuangweixieEntity aircraft && aircraft.isWreck()) {
         Dragonrise_reforge.LOGGER.info("[DR-WRECK] 保留残骸 {}", aircraft.getStringUUID());
      } else {
         RemotePilotHelper.discard(self);
      }
   }
}
