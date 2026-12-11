package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.data.gun.GunData;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GunData.class, remap = false)
public abstract class GunDataReloadCacheMixin {
   @Inject(method = "reloadAmmo(Lnet/minecraft/world/entity/Entity;Z)V", at = @At("HEAD"))
   private void dragonrise$invalidateBackupAmmoCache(Entity entity, boolean extraOne, CallbackInfo ci) {
      ((GunData)(Object)this).cachedBackupAmmo = -1;
   }
}
