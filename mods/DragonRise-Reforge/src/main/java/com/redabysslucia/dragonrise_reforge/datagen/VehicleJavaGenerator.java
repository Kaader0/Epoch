package com.redabysslucia.dragonrise_reforge.datagen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class VehicleJavaGenerator implements DataProvider {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final PackOutput output;
   private final ExistingFileHelper existingFileHelper;

   public VehicleJavaGenerator(PackOutput output, ExistingFileHelper existingFileHelper) {
      this.output = output;
      this.existingFileHelper = existingFileHelper;
   }

   public CompletableFuture<?> run(CachedOutput pOutput) {
      return CompletableFuture.runAsync(() -> {
         try {
            String workingDir = System.getProperty("user.dir").replace("\\run-data", "").replace("/run-data", "");
            Path geoPath = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/geo");
            Path bedrockPath = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/models/bedrock/vehicle");
            if (Files.exists(geoPath) || Files.exists(bedrockPath)) {
               Set<Path> inputFiles = new LinkedHashSet<>();
               if (Files.exists(geoPath)) {
                  try (DirectoryStream<Path> stream = Files.newDirectoryStream(geoPath, "*.geo.json")) {
                     for (Path p : stream) {
                        inputFiles.add(p);
                     }
                  }
               }

               if (Files.exists(bedrockPath)) {
                  try (DirectoryStream<Path> stream = Files.newDirectoryStream(bedrockPath, "*.geo.json")) {
                     for (Path p : stream) {
                        boolean duplicate = inputFiles.stream().anyMatch(ex -> ex.getFileName().equals(p.getFileName()));
                        if (!duplicate) {
                           inputFiles.add(p);
                        }
                     }
                  }
               }

               for (Path geoFile : inputFiles) {
                  this.processGeoFile(geoFile, workingDir);
               }
            }
         } catch (Exception var13) {
            throw new RuntimeException("Failed to process geo files", var13);
         }
      });
   }

   private void processGeoFile(Path geoFile, String workingDir) {
      try {
         String content = Files.readString(geoFile);
         JsonObject geoJson = JsonParser.parseString(content).getAsJsonObject();
         if (!this.hasBuildUnderObb(geoJson)) {
            return;
         }

         String baseName = geoFile.getFileName().toString().replace(".geo.json", "");
         String entityClassName = this.toPascalCase(baseName) + "Entity";
         String rendererClassName = this.toPascalCase(baseName) + "Renderer";
         String entityConstantName = baseName.toUpperCase();
         Path javaSourcePath = Path.of(workingDir).resolve("src/main/java/com/redabysslucia/dragonrise_reforge");
         Path entitiesPath = javaSourcePath.resolve("entities");
         Path rendererPath = javaSourcePath.resolve("client/renderer/entity");
         Path initPath = javaSourcePath.resolve("init");
         Files.createDirectories(entitiesPath);
         Files.createDirectories(rendererPath);
         Files.createDirectories(initPath);
         Path entityFile = entitiesPath.resolve(entityClassName + ".java");
         Path rendererFile = rendererPath.resolve(rendererClassName + ".java");
         boolean entityFileExisted = Files.exists(entityFile);
         if (!entityFileExisted) {
            String entityContent = this.generateEntityContent(baseName, entityClassName);
            Files.writeString(entityFile, entityContent);
         }

         if (!Files.exists(rendererFile)) {
            String rendererContent = this.generateRendererContent(baseName, entityClassName, rendererClassName);
            Files.writeString(rendererFile, rendererContent);
         }

         if (!entityFileExisted) {
            this.updateModEntities(initPath, baseName, entityClassName, entityConstantName);
            this.updateModEntityRenderers(initPath, baseName, entityClassName, rendererClassName, entityConstantName);
            this.updateModTabs(initPath, baseName, entityConstantName);
         }
      } catch (Exception var17) {
         System.err.println("[VehicleJavaGenerator] 跳过无法处理的模型 " + geoFile.getFileName() + " -> " + var17);
      }
   }

   private boolean hasBuildUnderObb(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         Map<String, JsonObject> boneMap = new HashMap<>();

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  boneMap.put(bone.get("name").getAsString(), bone);
               }
            }
         }

         for (JsonObject bone : boneMap.values()) {
            if (bone.get("name").getAsString().equals("Build")) {
               String parent = bone.has("parent") ? bone.get("parent").getAsString() : null;
               Set<String> visited = new HashSet<>();

               while (parent != null && visited.add(parent)) {
                  if (parent.toLowerCase().contains("obb")) {
                     return true;
                  }

                  JsonObject parentBone = boneMap.get(parent);
                  if (parentBone == null) {
                     break;
                  }

                  parent = parentBone.has("parent") ? parentBone.get("parent").getAsString() : null;
               }
            }
         }

         return false;
      }
   }

   private boolean isAircraft(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         Map<String, JsonObject> boneMap = new HashMap<>();
         boolean hasPlane = false;
         boolean hasObb = false;

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String name = bone.get("name").getAsString();
                  boneMap.put(name, bone);
                  if (name.equalsIgnoreCase("Plane")) {
                     hasPlane = true;
                  }

                  if (name.toLowerCase().contains("obb")) {
                     hasObb = true;
                  }
               }
            }
         }

         if (hasPlane && hasObb) {
            for (JsonObject bonex : boneMap.values()) {
               if (bonex.get("name").getAsString().equalsIgnoreCase("Plane")) {
                  String parent = bonex.has("parent") ? bonex.get("parent").getAsString() : null;
                  Set<String> visited = new HashSet<>();

                  while (parent != null && visited.add(parent)) {
                     if (parent.toLowerCase().contains("obb")) {
                        return true;
                     }

                     JsonObject parentBone = boneMap.get(parent);
                     if (parentBone == null) {
                        break;
                     }

                     parent = parentBone.has("parent") ? parentBone.get("parent").getAsString() : null;
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private boolean hasObbBone(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  if (bone.get("name").getAsString().toLowerCase().contains("obb")) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   private boolean hasBuildBone(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.equals("Build")) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   private void updateModEntities(Path initPath, String baseName, String entityClassName, String entityConstantName) throws Exception {
      Path modEntitiesFile = initPath.resolve("ModEntities.java");
      if (Files.exists(modEntitiesFile)) {
         String content = Files.readString(modEntitiesFile);
         if (!content.contains("public static final DeferredHolder<EntityType<?>, EntityType<" + entityClassName + ">> " + entityConstantName + " = register")) {
            String registrationCode = "    public static final DeferredHolder<EntityType<?>, EntityType<"
               + entityClassName
               + ">> "
               + entityConstantName
               + " = register(\""
               + baseName
               + "\",\n            EntityType.Builder.of("
               + entityClassName
               + "::new, MobCategory.MISC)\n                    .setTrackingRange(512)\n                    .setUpdateInterval(2)\n                    .fireImmune()\n                    .sized(4.0f, 2.9f)\n    );";
            String importLine = "import com.redabysslucia.dragonrise_reforge.entities." + entityClassName + ";";
            if (!content.contains(importLine)) {
               content = content.replace(
                  "package com.redabysslucia.dragonrise_reforge.init;", "package com.redabysslucia.dragonrise_reforge.init;\n\n" + importLine + "\n"
               );
            }

            content = this.insertAfterBlockEnd(content, "public static final DeferredHolder<EntityType<?>, EntityType<", "    );", registrationCode);
            Files.writeString(modEntitiesFile, content);
         }
      }
   }

   private void updateModEntityRenderers(Path initPath, String baseName, String entityClassName, String rendererClassName, String entityConstantName) throws Exception {
      Path modEntityRenderersFile = initPath.resolve("ModEntityRenderers.java");
      if (Files.exists(modEntityRenderersFile)) {
         String content = Files.readString(modEntityRenderersFile);
         if (!content.contains("event.registerEntityRenderer(ModEntities." + entityConstantName + ".get(), " + rendererClassName + "::new);")) {
            String registrationCode = "        event.registerEntityRenderer(ModEntities." + entityConstantName + ".get(), " + rendererClassName + "::new);";
            String rendererImportLine = "import com.redabysslucia.dragonrise_reforge.client.renderer.entity." + rendererClassName + ";";
            if (!content.contains(rendererImportLine)) {
               content = content.replace(
                  "package com.redabysslucia.dragonrise_reforge.init;", "package com.redabysslucia.dragonrise_reforge.init;\n\n" + rendererImportLine + "\n"
               );
            }

            content = this.insertAfterLast(content, "event.registerEntityRenderer(ModEntities.", registrationCode);
            Files.writeString(modEntityRenderersFile, content);
         }
      }
   }

   private void updateModTabs(Path initPath, String baseName, String entityConstantName) throws Exception {
      Path modTabsFile = initPath.resolve("ModTabs.java");
      if (Files.exists(modTabsFile)) {
         String content = Files.readString(modTabsFile);
         if (!content.contains("output.accept(ContainerBlockItem.createInstance(ModEntities." + entityConstantName + ".get()));")) {
            String tabCode = "                        output.accept(ContainerBlockItem.createInstance(ModEntities." + entityConstantName + ".get()));";
            content = this.insertAfterLast(content, "output.accept(ContainerBlockItem.createInstance(ModEntities.", tabCode);
            Files.writeString(modTabsFile, content);
         }
      }
   }

   private String insertAfterLast(String content, String marker, String newBlock) {
      int lastIdx = content.lastIndexOf(marker);
      if (lastIdx < 0) {
         return content;
      } else {
         String eol = content.contains("\r\n") ? "\r\n" : "\n";
         String indent = this.extractIndent(content, lastIdx);
         String aligned = this.alignBlock(newBlock, indent);
         int lineEnd = content.indexOf("\n", lastIdx);
         if (lineEnd == -1) {
            return content + eol + aligned + eol;
         } else {
            int insertPoint = lineEnd + 1;
            return content.substring(0, insertPoint) + aligned + eol + content.substring(insertPoint);
         }
      }
   }

   private String insertAfterBlockEnd(String content, String marker, String blockEndMarker, String newBlock) {
      int lastIdx = content.lastIndexOf(marker);
      if (lastIdx < 0) {
         return content;
      } else {
         String eol = content.contains("\r\n") ? "\r\n" : "\n";
         String indent = this.extractIndent(content, lastIdx);
         String aligned = this.alignBlock(newBlock, indent);
         int blockEndIdx = content.indexOf(blockEndMarker, lastIdx);
         int insertPoint;
         if (blockEndIdx >= 0) {
            int lineEnd = content.indexOf("\n", blockEndIdx);
            insertPoint = lineEnd >= 0 ? lineEnd + 1 : content.length();
         } else {
            int lineEnd = content.indexOf("\n", lastIdx);
            insertPoint = lineEnd >= 0 ? lineEnd + 1 : content.length();
         }

         return content.substring(0, insertPoint) + aligned + eol + content.substring(insertPoint);
      }
   }

   private String alignBlock(String newBlock, String indent) {
      String blockIndent = this.extractIndent(newBlock, 0);
      StringBuilder aligned = new StringBuilder();
      int start = 0;

      while (start <= newBlock.length()) {
         int nl = newBlock.indexOf(10, start);
         String line = nl >= 0 ? newBlock.substring(start, nl) : newBlock.substring(start);
         if (!line.isEmpty() && line.startsWith(blockIndent)) {
            aligned.append(indent).append(line.substring(blockIndent.length()));
         } else {
            aligned.append(line);
         }

         if (nl < 0) {
            break;
         }

         aligned.append('\n');
         start = nl + 1;
      }

      return aligned.toString();
   }

   private String extractIndent(String text, int offset) {
      int lineStart = text.lastIndexOf(10, offset) + 1;
      int i = lineStart;

      while (i < text.length() && text.charAt(i) == ' ') {
         i++;
      }

      return text.substring(lineStart, i);
   }

   private String toPascalCase(String name) {
      StringBuilder result = new StringBuilder();
      boolean capitalizeNext = true;

      for (char c : name.toCharArray()) {
         if (c == '_' || c == '-' || c == ' ') {
            capitalizeNext = true;
         } else if (capitalizeNext) {
            result.append(Character.toUpperCase(c));
            capitalizeNext = false;
         } else {
            result.append(Character.toLowerCase(c));
         }
      }

      return result.toString();
   }

   private String generateEntityContent(String baseName, String entityClassName) {
      String pascalName = this.toPascalCase(baseName);
      return "package com.redabysslucia.dragonrise_reforge.entities;\n\nimport com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;\nimport net.minecraft.world.entity.EntityType;\nimport net.minecraft.world.level.Level;\n\npublic class %s extends VehicleEntity {\n\n    public %s(EntityType<%s> type, Level world) {\n        super(type, world);\n    }\n\n}\n"
         .formatted(pascalName + "Entity", pascalName + "Entity", pascalName + "Entity");
   }

   private String generateRendererContent(String baseName, String entityClassName, String rendererClassName) {
      String pascalName = this.toPascalCase(baseName);
      return "package com.redabysslucia.dragonrise_reforge.client.renderer.entity;\n\nimport com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;\nimport com.redabysslucia.dragonrise_reforge.entities.%s;\nimport net.minecraft.client.renderer.entity.EntityRendererProvider;\n\npublic class %s extends GeoVehicleRenderer<%s> {\n    public %s(EntityRendererProvider.Context renderManager) {\n        super(renderManager);\n    }\n}\n"
         .formatted(pascalName + "Entity", pascalName + "Renderer", pascalName + "Entity", pascalName + "Renderer");
   }

   public String getName() {
      return "Vehicle Java Generator";
   }
}
