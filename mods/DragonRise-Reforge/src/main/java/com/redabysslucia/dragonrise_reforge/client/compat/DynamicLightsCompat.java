package com.redabysslucia.dragonrise_reforge.client.compat;

import com.redabysslucia.dragonrise_reforge.compat.SoftDependencies;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import dev.lambdaurora.lambdynlights.api.DynamicLightHandlers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import toni.sodiumdynamiclights.DynamicLightSource;
import toni.sodiumdynamiclights.SodiumDynamicLights;

@OnlyIn(Dist.CLIENT)
public final class DynamicLightsCompat {
   public static final String MOD_ID = "sodiumdynamiclights";

   private DynamicLightsCompat() {
   }

   public static boolean isLoaded() {
      return SoftDependencies.hasDynamicLights();
   }

   public static void registerStarShellHandler() {
      DynamicLightHandlers.registerDynamicLightHandler((EntityType)ModEntities.STAR_SHELL.get(), entity -> 15);
   }

   public static void removeLightSource(Entity entity) {
      SodiumDynamicLights dynamicLights = SodiumDynamicLights.get();
      if (dynamicLights != null && entity instanceof DynamicLightSource lightSource) {
         dynamicLights.removeLightSource(lightSource);
      }
   }
}
