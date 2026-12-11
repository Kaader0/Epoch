package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.atsuishio.superbwarfare.data.vehicle_skin.SkinInfo;
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkin;
import com.atsuishio.superbwarfare.entity.vehicle.VehicleModelEntry;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.model.VehicleModelReloadListener;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public class DragonriseVehicleRenderer<T extends VehicleEntity> extends GeoVehicleRenderer<T> {
   private static final String GLOW_SUFFIX = "_glow";
   private static final Map<VehicleEntity, DragonriseVehicleRenderer.CachedSkinModel> SKIN_MODEL_CACHE = new WeakHashMap<>();

   public DragonriseVehicleRenderer(Context renderManager) {
      super(renderManager);
   }

   public VehicleModelEntry getCurrentModelEntry(PoseStack poseStack, T entity) {
      VehicleModelEntry skinEntry = this.getSkinModelEntry(entity);
      return skinEntry != null ? skinEntry : super.getCurrentModelEntry(poseStack, entity);
   }

   public ResourceLocation getEmissiveTextureLocation(PoseStack poseStack, T entity) {
      VehicleModelEntry skinEntry = this.getSkinModelEntry(entity);
      return skinEntry != null && skinEntry.getEmissiveTexture() != null ? skinEntry.getEmissiveTexture() : super.getEmissiveTextureLocation(poseStack, entity);
   }

   @Nullable
   private VehicleModelEntry getSkinModelEntry(T entity) {
      String skinId = entity.getSkinId();
      if (skinId != null && !skinId.isBlank()) {
         String vehicleId = EntityType.getKey(entity.getType()).getPath();
         ResourceLocation modelPath = ResourceLocation.fromNamespaceAndPath(
            "dragonrise_reforge", "models/bedrock/vehicle/" + vehicleId + "_" + skinId + ".geo.json"
         );
         BakedBedrockModel baked = (BakedBedrockModel)VehicleModelReloadListener.INSTANCE.getModel(modelPath);
         DragonriseVehicleRenderer.CachedSkinModel cached = SKIN_MODEL_CACHE.get(entity);
         if (cached != null && cached.skinId.equals(skinId) && cached.baked == baked) {
            return cached.entry;
         } else if (baked == null) {
            SKIN_MODEL_CACHE.put(entity, new DragonriseVehicleRenderer.CachedSkinModel(skinId, null, null));
            return null;
         } else {
            SkinInfo skinInfo = VehicleSkin.getSkin(entity);
            ResourceLocation texture = skinInfo == null ? null : ResourceLocation.tryParse(skinInfo.getTexture());
            if (texture == null) {
               texture = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/" + vehicleId + "_" + skinId + ".png");
            }

            ResourceLocation glow = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/" + vehicleId + "_" + skinId + "_glow.png");
            if (!textureExists(glow)) {
               glow = null;
            }

            VehicleModelEntry entry = new VehicleModelEntry(new VehicleModelInstance(baked), texture, glow, 0);
            SKIN_MODEL_CACHE.put(entity, new DragonriseVehicleRenderer.CachedSkinModel(skinId, baked, entry));
            return entry;
         }
      } else {
         return null;
      }
   }

   private static boolean textureExists(ResourceLocation location) {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft != null && minecraft.getResourceManager().getResource(location).isPresent();
   }

   private static final class CachedSkinModel {
      final String skinId;
      @Nullable
      final Object baked;
      @Nullable
      final VehicleModelEntry entry;

      CachedSkinModel(String skinId, @Nullable Object baked, @Nullable VehicleModelEntry entry) {
         this.skinId = skinId;
         this.baked = baked;
         this.entry = entry;
      }
   }
}
