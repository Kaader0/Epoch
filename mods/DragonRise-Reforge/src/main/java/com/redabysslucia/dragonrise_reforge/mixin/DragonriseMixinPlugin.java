package com.redabysslucia.dragonrise_reforge.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class DragonriseMixinPlugin implements IMixinConfigPlugin {
   private static final String DYNAMIC_LIGHTS_MOD_ID = "sodiumdynamiclights";
   private static final String DYNAMIC_LIGHTS_MIXIN_PREFIX = "com.redabysslucia.dragonrise_reforge.mixin.DynamicLights";
   private static Boolean dynamicLightsLoaded;

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return mixinClassName.startsWith("com.redabysslucia.dragonrise_reforge.mixin.DynamicLights") ? isDynamicLightsLoaded() : true;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   private static boolean isDynamicLightsLoaded() {
      if (dynamicLightsLoaded == null) {
         try {
            LoadingModList modList = LoadingModList.get();
            dynamicLightsLoaded = modList != null && modList.getModFileById("sodiumdynamiclights") != null;
         } catch (Throwable var1) {
            dynamicLightsLoaded = false;
         }
      }

      return dynamicLightsLoaded;
   }
}
