package com.redabysslucia.dragonrise_reforge.datagen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class VehicleSkinGenerator implements DataProvider {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Pattern REGISTER_PATTERN = Pattern.compile("register\\(\"([a-z0-9_]+)\"");
   private static final Set<String> EXCLUDED_SUFFIXES = Set.of("icon", "glow", "icon_item", "outline");
   private static final Map<String, String> SKIN_NAMES = new TreeMap<>();
   private final PackOutput output;
   private final ExistingFileHelper existingFileHelper;

   private static boolean isExcludedSuffix(String suffix) {
      return EXCLUDED_SUFFIXES.contains(suffix) || suffix.endsWith("_glow");
   }

   public VehicleSkinGenerator(PackOutput output, ExistingFileHelper existingFileHelper) {
      this.output = output;
      this.existingFileHelper = existingFileHelper;
   }

   public CompletableFuture<?> run(CachedOutput pOutput) {
      return CompletableFuture.runAsync(() -> {
         try {
            String workingDir = System.getProperty("user.dir").replace("\\run-data", "").replace("/run-data", "");
            Path modEntitiesFile = Path.of(workingDir).resolve("src/main/java/com/redabysslucia/dragonrise_reforge/init/ModEntities.java");
            Path texDir = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/textures/entity");
            if (Files.exists(modEntitiesFile) && Files.exists(texDir)) {
               Set<String> vehicleIds = this.readVehicleIds(modEntitiesFile);
               if (!vehicleIds.isEmpty()) {
                  List<String> idsByLengthDesc = vehicleIds.stream().sorted(Comparator.comparingInt(String::length).reversed()).toList();
                  Map<String, Set<String>> skinsByVehicle = new TreeMap<>();

                  try (DirectoryStream<Path> stream = Files.newDirectoryStream(texDir, "*.png")) {
                     for (Path p : stream) {
                        String name = p.getFileName().toString().replace(".png", "");
                        if (!vehicleIds.contains(name)) {
                           for (String id : idsByLengthDesc) {
                              if (name.length() > id.length() + 1 && name.startsWith(id + "_")) {
                                 String suffix = name.substring(id.length() + 1);
                                 if (!isExcludedSuffix(suffix)) {
                                    skinsByVehicle.computeIfAbsent(id, k -> new TreeSet<>()).add(suffix);
                                 }
                                 break;
                              }
                           }
                        }
                     }
                  }

                  if (skinsByVehicle.isEmpty()) {
                     System.out.println("VehicleSkinGenerator: no skin textures found");
                  } else {
                     List<Path> dataDirs = new ArrayList<>();
                     dataDirs.add(Path.of(workingDir).resolve("src/main/resources/data/dragonrise_reforge/sbw/vehicle_skins"));
                     dataDirs.add(Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/sbw/vehicle_skins"));
                     dataDirs.add(Path.of(workingDir).resolve("bin/main/data/dragonrise_reforge/sbw/vehicle_skins"));
                     dataDirs.add(Path.of(workingDir).resolve("build/resources/main/data/dragonrise_reforge/sbw/vehicle_skins"));
                     int written = 0;

                     for (Entry<String, Set<String>> entry : skinsByVehicle.entrySet()) {
                        String idx = entry.getKey();

                        for (Path dir : dataDirs) {
                           Files.createDirectories(dir);
                           Path skinFile = dir.resolve(idx + ".json");
                           JsonObject json = this.readOrCreate(skinFile);
                           boolean changed = this.mergeSkins(json, idx, entry.getValue());
                           if (changed || !Files.exists(skinFile)) {
                              Files.writeString(skinFile, GSON.toJson(json));
                           }
                        }

                        written++;
                        System.out.println("VehicleSkinGenerator: " + idx + " -> " + String.join(", ", entry.getValue()));
                     }

                     System.out.println("VehicleSkinGenerator: generated/merged skins for " + written + " vehicle(s)");
                  }
               }
            }
         } catch (Exception var19) {
            throw new RuntimeException("Failed to generate vehicle skins", var19);
         }
      });
   }

   private Set<String> readVehicleIds(Path modEntitiesFile) throws Exception {
      String content = Files.readString(modEntitiesFile);
      Set<String> ids = new TreeSet<>();
      Matcher m = REGISTER_PATTERN.matcher(content);

      while (m.find()) {
         ids.add(m.group(1));
      }

      return ids;
   }

   private JsonObject readOrCreate(Path skinFile) {
      try {
         if (Files.exists(skinFile)) {
            return JsonParser.parseString(Files.readString(skinFile)).getAsJsonObject();
         }
      } catch (Exception var3) {
      }

      JsonObject json = new JsonObject();
      json.add("Skins", new JsonArray());
      return json;
   }

   private boolean mergeSkins(JsonObject json, String vehicleId, Set<String> skinIds) {
      JsonArray skins;
      if (json.has("Skins") && json.get("Skins").isJsonArray()) {
         skins = json.getAsJsonArray("Skins");
      } else {
         skins = new JsonArray();
         json.add("Skins", skins);
      }

      Set<String> existingIds = new LinkedHashSet<>();

      for (JsonElement e : skins) {
         if (e.isJsonObject() && e.getAsJsonObject().has("Id")) {
            existingIds.add(e.getAsJsonObject().get("Id").getAsString());
         }
      }

      boolean changed = false;

      for (String skinId : skinIds) {
         if (!existingIds.contains(skinId)) {
            JsonObject skin = new JsonObject();
            skin.addProperty("Id", skinId);
            skin.addProperty("Name", SKIN_NAMES.getOrDefault(skinId, skinId));
            skin.addProperty("Description", "使用喷漆罐喷涂的 " + SKIN_NAMES.getOrDefault(skinId, skinId) + "涂装");
            skin.addProperty("Texture", "dragonrise_reforge:textures/entity/" + vehicleId + "_" + skinId + ".png");
            skin.addProperty("Priority", 0);
            skins.add(skin);
            existingIds.add(skinId);
            changed = true;
         }
      }

      return changed;
   }

   public String getName() {
      return "DragonRise Vehicle Skin Generator";
   }

   static {
      SKIN_NAMES.put("sand", "沙漠涂装");
      SKIN_NAMES.put("green", "绿色涂装");
      SKIN_NAMES.put("ttsko", "TTSKO 涂装");
      SKIN_NAMES.put("ttsko1960", "TTSKO 1960 涂装");
      SKIN_NAMES.put("nato", "北约涂装");
      SKIN_NAMES.put("desert", "沙漠涂装");
      SKIN_NAMES.put("snow", "雪地涂装");
      SKIN_NAMES.put("woodland", "林地涂装");
   }
}
