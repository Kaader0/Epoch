package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.atsuishio.superbwarfare.entity.vehicle.VehicleModelEntry;
import com.atsuishio.superbwarfare.resource.model.VehicleModelReloadListener;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.AMX56Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class AMX56Renderer extends GeoVehicleRenderer<AMX56Entity> {
   private static final String NATO_SKIN = "nato";
   private static final ResourceLocation NATO_MODEL = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "models/bedrock/vehicle/amx56nato.geo.json");
   private static final ResourceLocation NATO_TEXTURE = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/amx56nato.png");
   private VehicleModelEntry natoEntry;
   private boolean natoUnavailable;

   public AMX56Renderer(Context renderManager) {
      super(renderManager);
   }

   public VehicleModelEntry getCurrentModelEntry(PoseStack poseStack, AMX56Entity entity) {
      if ("nato".equals(entity.getSkinId())) {
         VehicleModelEntry entry = this.natoEntry();
         if (entry != null) {
            return entry;
         }
      }

      return super.getCurrentModelEntry(poseStack, entity);
   }

   private VehicleModelEntry natoEntry() {
      if (this.natoEntry == null && !this.natoUnavailable) {
         BakedBedrockModel model = (BakedBedrockModel)VehicleModelReloadListener.INSTANCE.getModel(NATO_MODEL);
         if (model == null) {
            this.natoUnavailable = true;
            return null;
         }

         this.natoEntry = new VehicleModelEntry(new VehicleModelInstance(model), NATO_TEXTURE, null, 0);
      }

      return this.natoEntry;
   }
}
