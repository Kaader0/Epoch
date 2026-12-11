package com.redabysslucia.dragonrise_reforge.init;

import com.redabysslucia.dragonrise_reforge.recipe.SignalFlareDyeRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {
   public static final DeferredRegister<RecipeSerializer<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, "dragonrise_reforge");
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SignalFlareDyeRecipe>> SIGNAL_FLARE_DYE = REGISTRY.register(
      "signal_flare_dye", SignalFlareDyeRecipe.Serializer::new
   );
}
