package com.redabysslucia.dragonrise_reforge.datagen;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class MeshModelNormalRemover implements DataProvider {
   private final PackOutput output;
   private final ExistingFileHelper existingFileHelper;

   public MeshModelNormalRemover(PackOutput output, ExistingFileHelper existingFileHelper) {
      this.output = output;
      this.existingFileHelper = existingFileHelper;
   }

   public CompletableFuture<?> run(CachedOutput pOutput) {
      return CompletableFuture.runAsync(() -> {
         try {
            String workingDir = System.getProperty("user.dir").replace("\\run-data", "").replace("/run-data", "");
            List<Path> dirs = new ArrayList<>();
            Path bedrock = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/models/bedrock/vehicle");
            Path geo = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/geo");
            if (Files.exists(bedrock)) {
               dirs.add(bedrock);
            }

            if (Files.exists(geo)) {
               dirs.add(geo);
            }

            int cleaned = 0;

            for (Path dir : dirs) {
               try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.geo.json")) {
                  for (Path file : stream) {
                     String content = Files.readString(file);
                     String modified = removeNormals(content);
                     if (!modified.equals(content)) {
                        Files.writeString(file, modified);
                        cleaned++;
                        System.out.println("MeshModelNormalRemover: removed normals from " + dir.getFileName() + "/" + file.getFileName());
                     }
                  }
               }
            }

            System.out.println("MeshModelNormalRemover: cleaned " + cleaned + " model file(s)");
         } catch (Exception var14) {
            throw new RuntimeException("Failed to remove normals from mesh models", var14);
         }
      });
   }

   static String removeNormals(String content) {
      StringBuilder sb = new StringBuilder(content.length());
      int searchFrom = 0;

      while (true) {
         int i = content.indexOf("\"normals\"", searchFrom);
         if (i < 0) {
            break;
         }

         int colon = content.indexOf(58, i);
         if (colon < 0) {
            break;
         }

         int bracket = content.indexOf(91, colon);
         if (bracket < 0) {
            break;
         }

         int depth = 0;

         int j;
         for (j = bracket; j < content.length(); j++) {
            char c = content.charAt(j);
            if (c == '[') {
               depth++;
            } else if (c == ']') {
               if (--depth == 0) {
                  break;
               }
            }
         }

         if (depth != 0 || j >= content.length()) {
            break;
         }

         int end = j + 1;
         int delStart = i;
         int delEnd = end;
         int t = i - 1;

         while (t >= 0 && Character.isWhitespace(content.charAt(t))) {
            t--;
         }

         if (t >= 0 && content.charAt(t) == ',') {
            delStart = t;
         } else {
            t = end;

            while (t < content.length() && Character.isWhitespace(content.charAt(t))) {
               t++;
            }

            if (t < content.length() && content.charAt(t) == ',') {
               delEnd = t + 1;
            }
         }

         sb.append(content, searchFrom, delStart);
         searchFrom = delEnd;
      }

      sb.append(content, searchFrom, content.length());
      return sb.toString();
   }

   public String getName() {
      return "DragonRise Mesh Model Normal Remover";
   }
}
