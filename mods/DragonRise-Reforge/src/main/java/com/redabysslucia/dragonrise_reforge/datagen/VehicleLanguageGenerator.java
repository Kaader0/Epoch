package com.redabysslucia.dragonrise_reforge.datagen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class VehicleLanguageGenerator implements DataProvider {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final PackOutput output;
   private final ExistingFileHelper existingFileHelper;

   public VehicleLanguageGenerator(PackOutput output, ExistingFileHelper existingFileHelper) {
      this.output = output;
      this.existingFileHelper = existingFileHelper;
   }

   public CompletableFuture<?> run(CachedOutput pOutput) {
      return CompletableFuture.runAsync(() -> {
         try {
            String workingDir = System.getProperty("user.dir").replace("\\run-data", "").replace("/run-data", "");
            Path vehiclesDir = Path.of(workingDir).resolve("src/main/resources/data/dragonrise_reforge/sbw/vehicles");
            Path langDir = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/lang");
            if (!Files.exists(vehiclesDir)) {
               System.out.println("Vehicles directory not found: " + vehiclesDir);
            } else {
               Map<String, String> existingVehicleFiles = new HashMap<>();
               Map<String, String> allNames = new HashMap<>();

               try (DirectoryStream<Path> stream = Files.newDirectoryStream(vehiclesDir, "*.json")) {
                  for (Path vehicleFile : stream) {
                     String fileName = vehicleFile.getFileName().toString().replace(".json", "");
                     existingVehicleFiles.put("info.dragonrise_reforge." + fileName, fileName);
                     existingVehicleFiles.put("entity.dragonrise_reforge." + fileName, fileName);
                     this.extractNamesFromFile(vehicleFile, allNames);
                  }
               }

               if (!allNames.isEmpty()) {
                  this.updateLanguageFile(langDir.resolve("zh_cn.json"), allNames, existingVehicleFiles);
                  this.updateLanguageFile(langDir.resolve("en_us.json"), allNames, existingVehicleFiles);
               }
            }
         } catch (Exception var12) {
            throw new RuntimeException("Failed to generate language files", var12);
         }
      });
   }

   private void extractNamesFromFile(Path vehicleFile, Map<String, String> allNames) {
      try {
         String fileName = vehicleFile.getFileName().toString().replace(".json", "");
         allNames.put("info.dragonrise_reforge." + fileName, "");
         allNames.put("entity.dragonrise_reforge." + fileName, "");
         String content = Files.readString(vehicleFile);
         JsonObject vehicleJson = (JsonObject)GSON.fromJson(content, JsonObject.class);
         if (vehicleJson.has("Weapons")) {
            JsonObject weapons = vehicleJson.getAsJsonObject("Weapons");

            for (Entry<String, JsonElement> weaponEntry : weapons.entrySet()) {
               JsonObject weapon = weaponEntry.getValue().getAsJsonObject();
               this.extractNameFromObject(weapon, allNames);
               if (weapon.has("AmmoType")) {
                  JsonElement ammoType = weapon.get("AmmoType");
                  this.extractNamesFromAmmoType(ammoType, allNames);
               }
            }
         }
      } catch (Exception var11) {
         System.err.println("Failed to process file: " + vehicleFile.getFileName());
         var11.printStackTrace();
      }
   }

   private void extractNamesFromAmmoType(JsonElement ammoType, Map<String, String> allNames) {
      if (ammoType.isJsonArray()) {
         for (JsonElement element : ammoType.getAsJsonArray()) {
            if (element.isJsonObject()) {
               JsonObject ammoObj = element.getAsJsonObject();
               if (ammoObj.has("Override")) {
                  JsonObject override = ammoObj.getAsJsonObject("Override");
                  this.extractNameFromObject(override, allNames);
               }
            }
         }
      }
   }

   private void extractNameFromObject(JsonObject obj, Map<String, String> allNames) {
      if (obj.has("Name")) {
         String nameKey = obj.get("Name").getAsString();
         if (!nameKey.isEmpty() && !allNames.containsKey(nameKey)) {
            allNames.put(nameKey, "");
         }
      }
   }

   private void updateLanguageFile(Path langFile, Map<String, String> newEntries, Map<String, String> existingVehicleFiles) {
      try {
         JsonObject langJson;
         if (Files.exists(langFile)) {
            String content = Files.readString(langFile);
            langJson = (JsonObject)GSON.fromJson(content, JsonObject.class);
         } else {
            langJson = new JsonObject();
         }

         Iterator<Entry<String, JsonElement>> iterator = langJson.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<String, JsonElement> entry = iterator.next();
            String key = entry.getKey();
            boolean shouldRemove = false;
            if ((key.startsWith("info.dragonrise_reforge.") || key.startsWith("entity.dragonrise_reforge.")) && !existingVehicleFiles.containsKey(key)) {
               shouldRemove = true;
            } else if (key.startsWith("dragonrise_reforge:") && !newEntries.containsKey(key)) {
               shouldRemove = true;
            }

            if (shouldRemove) {
               iterator.remove();
               System.out.println("Removed orphaned key: " + key);
            }
         }

         for (Entry<String, String> entryx : newEntries.entrySet()) {
            String keyx = entryx.getKey();
            if (!langJson.has(keyx)) {
               langJson.addProperty(keyx, entryx.getValue());
            } else {
               String existingValue = langJson.get(keyx).getAsString();
               if (existingValue.equals(keyx)) {
                  langJson.addProperty(keyx, "");
               }
            }
         }

         TreeMap<String, Object> sortedJson = new TreeMap<>();

         for (Entry<String, JsonElement> entryxx : langJson.entrySet()) {
            if (entryxx.getValue().isJsonPrimitive()) {
               sortedJson.put(entryxx.getKey(), entryxx.getValue().getAsString());
            } else {
               sortedJson.put(entryxx.getKey(), entryxx.getValue());
            }
         }

         Files.createDirectories(langFile.getParent());
         Files.writeString(langFile, GSON.toJson(sortedJson));
         System.out.println("Updated language file: " + langFile.getFileName());
      } catch (IOException var10) {
         System.err.println("Failed to update language file: " + langFile.getFileName());
         var10.printStackTrace();
      }
   }

   public String getName() {
      return "Vehicle Language Generator";
   }
}
