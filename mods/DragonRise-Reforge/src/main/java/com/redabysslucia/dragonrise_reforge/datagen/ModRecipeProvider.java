package com.redabysslucia.dragonrise_reforge.datagen;

import com.redabysslucia.dragonrise_reforge.init.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags.Items;
import org.jetbrains.annotations.NotNull;

public class ModRecipeProvider extends RecipeProvider {
   private static final TagKey<Item> DYES = commonItemTag("dyes");

   public ModRecipeProvider(PackOutput pOutput, CompletableFuture<Provider> pRegistries) {
      super(pOutput, pRegistries);
   }

   private static ResourceLocation loc(String path) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", path);
   }

   private static TagKey<Item> commonItemTag(String path) {
      return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
   }

   private static String getItemName(Item item) {
      return BuiltInRegistries.ITEM.getKey(item).getPath();
   }

   protected void buildRecipes(@NotNull RecipeOutput writer) {
      buildMiscRecipes(writer);
      buildArmorRecipes(writer);
   }

   private static void buildMiscRecipes(RecipeOutput writer) {
      ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)ModItems.SPRAY_CAN.get())
         .pattern("III")
         .pattern("IDI")
         .pattern("III")
         .define('I', Items.INGOTS_IRON)
         .define('D', DYES)
         .unlockedBy(getHasName(net.minecraft.world.item.Items.IRON_INGOT), has(Items.INGOTS_IRON))
         .save(writer, loc(getItemName((Item)ModItems.SPRAY_CAN.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.MISC, (ItemLike)ModItems.KEVLAR.get())
         .pattern("LLL")
         .pattern("LHL")
         .pattern("LLL")
         .define('L', net.minecraft.world.item.Items.LEATHER)
         .define('H', net.minecraft.world.item.Items.HONEYCOMB)
         .unlockedBy(getHasName(net.minecraft.world.item.Items.LEATHER), has(net.minecraft.world.item.Items.LEATHER))
         .save(writer, loc(getItemName((Item)ModItems.KEVLAR.get())));
   }

   private static void buildArmorRecipes(RecipeOutput writer) {
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.MSV_CHEST.get())
         .pattern("KDK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_YELLOW)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.MSV_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.GORKA3.get())
         .pattern("KFK")
         .pattern("KKK")
         .pattern("KKK")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('F', Items.INGOTS_IRON)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.GORKA3.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.GORKA3_LEGGINGS.get())
         .pattern("KFK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('F', Items.INGOTS_IRON)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.GORKA3_LEGGINGS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.ALJIN_HELMET.get())
         .pattern("KKK")
         .pattern("KFK")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('F', Items.INGOTS_IRON)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.ALJIN_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.MED21_CHEST.get())
         .pattern("KRK")
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('R', Items.DYES_RED)
         .define('D', Items.DYES_GREEN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.MED21_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.T21_HELMET.get())
         .pattern("KGK")
         .pattern("KDK")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('G', Items.DYES_GRAY)
         .define('D', Items.DYES_GREEN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.T21_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.FAST_HELMET.get())
         .pattern("KKK")
         .pattern("KDK")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_YELLOW)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.FAST_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.SNIPER21_HELMET.get())
         .pattern("LOL")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('L', net.minecraft.world.item.Items.OAK_LEAVES)
         .define('O', net.minecraft.world.item.Items.OAK_LOG)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.SNIPER21_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.PANTS21.get())
         .pattern("KGK")
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('G', Items.DYES_GRAY)
         .define('D', Items.DYES_GREEN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.PANTS21.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.MSV_PANTS.get())
         .pattern("KDK")
         .pattern("KKK")
         .pattern("KKK")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_YELLOW)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.MSV_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.DESERT07_HELMET.get())
         .pattern("KSK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('S', net.minecraft.world.item.Items.SAND)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.DESERT07_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.DESERT07_CHEST.get())
         .pattern("KSK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('S', net.minecraft.world.item.Items.SAND)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.DESERT07_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.DESERT07_PANTS.get())
         .pattern("KSK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('S', net.minecraft.world.item.Items.SAND)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.DESERT07_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.OCEAN07_HELMET.get())
         .pattern("KBK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('B', Items.DYES_BLUE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.OCEAN07_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.OCEAN07_CHEST.get())
         .pattern("KBK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('B', Items.DYES_BLUE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.OCEAN07_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.OCEAN07_PANTS.get())
         .pattern("KBK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('B', Items.DYES_BLUE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.OCEAN07_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.UN_HELMET.get())
         .pattern("KLK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('L', Items.DYES_LIGHT_BLUE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.UN_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.KR06_HELMET.get())
         .pattern("KNK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('N', Items.DYES_BLACK)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.KR06_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.KR06_CHEST.get())
         .pattern("KNK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('N', Items.DYES_BLACK)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.KR06_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.KR06_PANTS.get())
         .pattern("KNK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('N', Items.DYES_BLACK)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.KR06_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.JUNGLE07_HELMET.get())
         .pattern("KGK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('G', Items.DYES_GREEN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.JUNGLE07_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.JUNGLE07_CHEST.get())
         .pattern("KGK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('G', Items.DYES_GREEN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.JUNGLE07_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.JUNGLE07_PANTS.get())
         .pattern("KGK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('G', Items.DYES_GREEN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.JUNGLE07_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.JUNGLE07_MEDIC_HELMET.get())
         .pattern("KRK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('R', Items.DYES_RED)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.JUNGLE07_MEDIC_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.JUNGLE07_MEDIC_CHEST.get())
         .pattern("KRK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('R', Items.DYES_RED)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.JUNGLE07_MEDIC_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.JUNGLE07_MEDIC_PANTS.get())
         .pattern("KRK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('R', Items.DYES_RED)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.JUNGLE07_MEDIC_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.UKRAINIAN_SOLDIER_HELMET.get())
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_CYAN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.UKRAINIAN_SOLDIER_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.UKRAINIAN_SOLDIER_CHEST.get())
         .pattern("KDK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_CYAN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.UKRAINIAN_SOLDIER_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.UKRAINIAN_SOLDIER_PANTS.get())
         .pattern("K K")
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_CYAN)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.UKRAINIAN_SOLDIER_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.CHINESE_DESERT_HELMET.get())
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_ORANGE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.CHINESE_DESERT_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.CHINESE_DESERT_CHEST.get())
         .pattern("KDK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_ORANGE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.CHINESE_DESERT_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.CHINESE_DESERT_PANTS.get())
         .pattern("K K")
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_ORANGE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.CHINESE_DESERT_PANTS.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.RUSSIAN_SOLDIER_HELMET.get())
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_WHITE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.RUSSIAN_SOLDIER_HELMET.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.RUSSIAN_SOLDIER_CHEST.get())
         .pattern("KDK")
         .pattern("K K")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_WHITE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.RUSSIAN_SOLDIER_CHEST.get())));
      ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, (ItemLike)ModItems.RUSSIAN_SOLDIER_PANTS.get())
         .pattern("K K")
         .pattern("KDK")
         .pattern("K K")
         .define('K', (ItemLike)ModItems.KEVLAR.get())
         .define('D', Items.DYES_WHITE)
         .unlockedBy(getHasName((ItemLike)ModItems.KEVLAR.get()), has((ItemLike)ModItems.KEVLAR.get()))
         .save(writer, loc(getItemName((Item)ModItems.RUSSIAN_SOLDIER_PANTS.get())));
   }
}
