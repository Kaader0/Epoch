package com.redabysslucia.dragonrise_reforge.compat;

import net.neoforged.fml.ModList;

public final class SoftDependencies {
   public static final String DYNAMIC_LIGHTS = "sodiumdynamiclights";

   private SoftDependencies() {
   }

   public static boolean hasDynamicLights() {
      ModList modList = ModList.get();
      return modList != null && modList.isLoaded("sodiumdynamiclights");
   }
}
