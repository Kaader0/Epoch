package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AerialBombEntity.class)
public class AerialBombEntitySelfHitMixin {
   @Redirect(
      method = "afterHitEntity",
      at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/entity/Entity;getVehicle()Lnet/minecraft/world/entity/Entity;")
   )
   private Entity dragonrise$ownerVehicleAsRemoteAircraft(Entity owner) {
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
