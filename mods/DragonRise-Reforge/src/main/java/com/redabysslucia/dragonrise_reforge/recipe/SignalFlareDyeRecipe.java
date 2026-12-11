package com.redabysslucia.dragonrise_reforge.recipe;

import com.atsuishio.superbwarfare.item.IDyeableSmokeItem;
import com.redabysslucia.dragonrise_reforge.init.ModItems;
import com.redabysslucia.dragonrise_reforge.init.ModRecipeSerializers;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class SignalFlareDyeRecipe extends CustomRecipe {
   public SignalFlareDyeRecipe(CraftingBookCategory category) {
      super(category);
   }

   private static SignalFlareDyeRecipe.Found find(CraftingInput inv) {
      ItemStack flare = ItemStack.EMPTY;
      ItemStack dye = ItemStack.EMPTY;

      for (int i = 0; i < inv.size(); i++) {
         ItemStack s = inv.getItem(i);
         if (!s.isEmpty()) {
            if (s.getItem() == ModItems.SIGNAL_FLARE.get()) {
               if (!flare.isEmpty()) {
                  return new SignalFlareDyeRecipe.Found(ItemStack.EMPTY, ItemStack.EMPTY);
               }

               flare = s;
            } else {
               if (!(s.getItem() instanceof DyeItem)) {
                  return new SignalFlareDyeRecipe.Found(ItemStack.EMPTY, ItemStack.EMPTY);
               }

               if (!dye.isEmpty()) {
                  return new SignalFlareDyeRecipe.Found(ItemStack.EMPTY, ItemStack.EMPTY);
               }

               dye = s;
            }
         }
      }

      return new SignalFlareDyeRecipe.Found(flare, dye);
   }

   public boolean matches(CraftingInput inv, Level level) {
      SignalFlareDyeRecipe.Found f = find(inv);
      return !f.flare().isEmpty() && !f.dye().isEmpty();
   }

   public ItemStack assemble(CraftingInput inv, Provider registries) {
      SignalFlareDyeRecipe.Found f = find(inv);
      if (!f.flare().isEmpty() && !f.dye().isEmpty()) {
         int color = ((DyeItem)f.dye().getItem()).getDyeColor().getMapColor().col;
         ItemStack result = f.flare().copy();
         result.setCount(1);
         if (result.getItem() instanceof IDyeableSmokeItem dyeable) {
            dyeable.setColor(result, color);
         }

         return result;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public boolean canCraftInDimensions(int w, int h) {
      return w * h >= 2;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipeSerializers.SIGNAL_FLARE_DYE.get();
   }

   private record Found(ItemStack flare, ItemStack dye) {
   }

   public static class Serializer extends SimpleCraftingRecipeSerializer<SignalFlareDyeRecipe> {
      public Serializer() {
         super(SignalFlareDyeRecipe::new);
      }
   }
}
