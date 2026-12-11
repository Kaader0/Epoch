package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FastThrowableProjectile.class)
public class FastThrowableProjectileSelfHitMixin {
   @Redirect(
      method = "onHit",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hasIndirectPassenger(Lnet/minecraft/world/entity/Entity;)Z")
   )
   private boolean dragonrise$exemptRemoteAircraft(Entity hitEntity, Entity passenger) {
      return hitEntity.hasIndirectPassenger(passenger) || RemotePilotHelper.isRemoteControlledVehicle(hitEntity, passenger);
   }
}
