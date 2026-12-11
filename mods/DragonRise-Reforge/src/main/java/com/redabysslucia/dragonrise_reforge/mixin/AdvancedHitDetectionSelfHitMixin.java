package com.redabysslucia.dragonrise_reforge.mixin;

import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.atsuishio.superbwarfare.entity.projectile.IAdvancedHitDetection$DefaultImpls")
public class AdvancedHitDetectionSelfHitMixin {
   @Redirect(
      method = "findEntitiesOnPath",
      at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/entity/Entity;getVehicle()Lnet/minecraft/world/entity/Entity;")
   )
   private static Entity dragonrise$ownerVehicleAsRemoteAircraft(Entity owner) {
      Entity ridden = owner.getVehicle();
      if (ridden != null) {
         return ridden;
      } else {
         if (owner instanceof Player player) {
            ShuangweixieEntity aircraft = RemotePilotHelper.remoteAircraft(player);
            if (aircraft != null) {
               return aircraft;
            }
         }

         return null;
      }
   }
}
