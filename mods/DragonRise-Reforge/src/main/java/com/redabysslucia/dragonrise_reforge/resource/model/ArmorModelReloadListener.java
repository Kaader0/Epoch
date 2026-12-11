package com.redabysslucia.dragonrise_reforge.resource.model;

import com.github.mcmodderanchor.simplebedrockmodel.v1.client.model.BedrockArmorModel;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockAnimationFile;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.BedrockModelPOJO;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

public class ArmorModelReloadListener extends BedrockModelReloadListener<BedrockArmorModel> {
   public static final ArmorModelReloadListener INSTANCE = new ArmorModelReloadListener();

   private ArmorModelReloadListener() {
      super("models/bedrock/armor", "animations/bedrock/armor");
   }

   @Override
   protected void apply(Map<ResourceLocation, BedrockModelPOJO> map, ResourceManager resourceManager, ProfilerFiller profiler) {
      super.apply(map, resourceManager, profiler);

      for (Entry<ResourceLocation, BedrockModelPOJO> entry : map.entrySet()) {
         this.models.put(entry.getKey(), new BedrockArmorModel(entry.getValue()));
      }

      for (Entry<ResourceLocation, BedrockAnimationFile> entry : this.animFiles.entrySet()) {
         ResourceLocation id = this.animPathToIds.get(entry.getKey());
         if (id != null) {
            ResourceLocation path = this.idToModelPaths.get(id);
            if (path != null) {
               BedrockArmorModel model = this.models.get(path);
               if (model != null) {
                  List<BedrockAnimation> animations = BedrockAnimation.createAnimation(entry.getValue(), model);
                  this.animations.put(entry.getKey(), animations);
               }
            }
         }
      }

      this.animFiles.clear();
   }
}
