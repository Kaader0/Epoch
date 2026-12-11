package com.redabysslucia.dragonrise_reforge.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = "dragonrise_reforge", bus = Bus.MOD)
public class DataGenerators {
   @SubscribeEvent
   public static void gatherData(GatherDataEvent event) {
      DataGenerator generator = event.getGenerator();
      PackOutput packOutput = generator.getPackOutput();
      ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
      generator.addProvider(event.includeServer(), new ModRecipeProvider(packOutput, event.getLookupProvider()));
      generator.addProvider(event.includeServer(), new ModWreckageLootProvider(packOutput, existingFileHelper));
      generator.addProvider(event.includeServer(), new GeoOBBDataProvider(packOutput, existingFileHelper));
      generator.addProvider(event.includeServer(), new VehicleJavaGenerator(packOutput, existingFileHelper));
      generator.addProvider(event.includeServer(), new VehicleLanguageGenerator(packOutput, existingFileHelper));
      generator.addProvider(event.includeServer(), new MeshModelNormalRemover(packOutput, existingFileHelper));
      generator.addProvider(event.includeServer(), new VehicleSkinGenerator(packOutput, existingFileHelper));
      generator.addProvider(event.includeServer(), new VehicleDataCompletenessChecker(packOutput, existingFileHelper));
   }
}
