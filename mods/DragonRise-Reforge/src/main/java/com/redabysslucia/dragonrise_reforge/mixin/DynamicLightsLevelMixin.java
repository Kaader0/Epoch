package com.redabysslucia.dragonrise_reforge.mixin;

import com.redabysslucia.dragonrise_reforge.entities.special.StarShellEntity;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.sodiumdynamiclights.DynamicLightSource;
import toni.sodiumdynamiclights.SodiumDynamicLights;

@Mixin(value = SodiumDynamicLights.class, remap = false)
public abstract class DynamicLightsLevelMixin {
   @Inject(method = "maxDynamicLightLevel", at = @At("HEAD"), cancellable = true)
   private static void dragonrise_starShellLight(BlockPos pos, DynamicLightSource lightSource, double currentLightLevel, CallbackInfoReturnable<Double> cir) {
      if (lightSource instanceof StarShellEntity) {
         double R = 72.0;
         double dx = pos.getX() + 0.5 - lightSource.sdl$getDynamicLightX();
         double dy = pos.getY() + 0.5 - lightSource.sdl$getDynamicLightY();
         double dz = pos.getZ() + 0.5 - lightSource.sdl$getDynamicLightZ();
         double distSq = dx * dx + dy * dy + dz * dz;
         if (!(distSq > R * R)) {
            double t = Math.sqrt(distSq) / R;
            double attenuation = 1.0 - t * t * t;
            double lightLevel = 15.0 * attenuation;
            if (lightLevel > currentLightLevel) {
               cir.setReturnValue(Math.max(lightLevel, currentLightLevel));
            }
         }
      }
   }
}
