package com.redabysslucia.dragonrise_reforge.client.renderer.entity.atmg;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.atmg.R9M133Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class R9M133Renderer extends GeoVehicleRenderer<R9M133Entity> {
   public R9M133Renderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(R9M133Entity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      BoneState missile = instance.getBone("move_missile");
      if (missile != null) {
         missile.visible = entity.roundState() != 0;
      }
   }
}
