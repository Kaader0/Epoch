package com.redabysslucia.dragonrise_reforge.mixin;

import com.redabysslucia.dragonrise_reforge.entities.special.StarShellEntity;
import java.lang.reflect.Field;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.sodiumdynamiclights.DynamicLightSource;
import toni.sodiumdynamiclights.SodiumDynamicLights;

@Mixin(value = SodiumDynamicLights.class, remap = false)
public abstract class DynamicLightsUpdateMixin {
   @Inject(method = "updateTracking", at = @At("HEAD"))
   private static void dragonrise_forceStarShellLight(DynamicLightSource lightSource, CallbackInfo ci) {
      if (lightSource instanceof StarShellEntity) {
         Entity entity = (Entity)lightSource;

         try {
            Field field = Entity.class.getDeclaredField("sodiumdynamiclights$luminance");
            field.setAccessible(true);
            field.setInt(entity, 15);
         } catch (IllegalAccessException | NoSuchFieldException var4) {
         }

         SodiumDynamicLights dl = SodiumDynamicLights.get();
         if (dl != null && !dl.containsLightSource(lightSource)) {
            dl.addLightSource(lightSource);
         }
      }
   }
}
