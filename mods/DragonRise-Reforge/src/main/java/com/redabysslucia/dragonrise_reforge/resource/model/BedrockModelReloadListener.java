package com.redabysslucia.dragonrise_reforge.resource.model;

import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.GsonUtil;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockAnimationFile;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO;
import com.google.gson.Gson;
import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

public abstract class BedrockModelReloadListener<T> extends SimplePreparableReloadListener<Map<ResourceLocation, BedrockModelPOJO>> {
   protected final String modelPath;
   protected final String animPath;
   protected final Gson gson;
   protected final Map<ResourceLocation, T> models = new HashMap<>();
   protected final Map<ResourceLocation, BedrockAnimationFile> animFiles = new HashMap<>();
   protected final Map<ResourceLocation, List<BedrockAnimation>> animations = new HashMap<>();
   protected final Map<ResourceLocation, ResourceLocation> idToModelPaths = new HashMap<>();
   protected final Map<ResourceLocation, ResourceLocation> animPathToIds = new HashMap<>();

   public BedrockModelReloadListener(String modelPath) {
      this(modelPath, "");
   }

   public BedrockModelReloadListener(String modelPath, String animPath) {
      this.modelPath = modelPath;
      this.animPath = animPath;
      this.gson = GsonUtil.CLIENT_GSON;
   }

   protected Map<ResourceLocation, BedrockModelPOJO> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
      Map<ResourceLocation, BedrockModelPOJO> map = new HashMap<>();
      FileToIdConverter modelConverter = FileToIdConverter.json(this.modelPath);

      for (Entry<ResourceLocation, Resource> entry : modelConverter.listMatchingResources(resourceManager).entrySet()) {
         ResourceLocation location = entry.getKey();
         ResourceLocation id = modelConverter.fileToId(location);
         id = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath().replace(".geo", ""));

         try {
            BufferedReader reader = entry.getValue().openAsReader();

            try {
               BedrockModelPOJO pojo = (BedrockModelPOJO)GsonHelper.fromJson(this.gson, reader, BedrockModelPOJO.class);
               BedrockModelPOJO existed = map.put(location, pojo);
               this.idToModelPaths.put(id, location);
               if (existed != null) {
                  throw new IllegalStateException("Duplicate model resource " + location);
               }
            } finally {
               reader.close();
            }
         } catch (Exception var25) {
            Dragonrise_reforge.LOGGER.error("Error while reading model {}", location, var25);
         }
      }

      if (!this.animPath.isEmpty()) {
         FileToIdConverter animConverter = FileToIdConverter.json(this.animPath);

         for (Entry<ResourceLocation, Resource> entry : animConverter.listMatchingResources(resourceManager).entrySet()) {
            ResourceLocation location = entry.getKey();
            ResourceLocation id = animConverter.fileToId(location);
            id = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath().replace(".animation", ""));

            try {
               BufferedReader reader = entry.getValue().openAsReader();

               try {
                  BedrockAnimationFile file = (BedrockAnimationFile)GsonHelper.fromJson(this.gson, reader, BedrockAnimationFile.class);
                  BedrockAnimationFile existed = this.animFiles.put(location, file);
                  this.animPathToIds.put(location, id);
                  if (existed != null) {
                     throw new IllegalStateException("Duplicate animation resource " + location);
                  }
               } finally {
                  reader.close();
               }
            } catch (Exception var23) {
               Dragonrise_reforge.LOGGER.error("Error while reading animation {}", location, var23);
            }
         }
      }

      return map;
   }

   protected void apply(Map<ResourceLocation, BedrockModelPOJO> map, ResourceManager resourceManager, ProfilerFiller profiler) {
      this.models.clear();
      this.animations.clear();
   }

   public T getModel(ResourceLocation path) {
      return this.models.get(path);
   }

   public List<BedrockAnimation> getAnimation(ResourceLocation path) {
      return this.animations.get(path);
   }
}
