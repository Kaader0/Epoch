package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.F4UEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;

public class F4URenderer extends GeoVehicleRenderer<F4UEntity> {
   public F4URenderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(F4UEntity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      BoneState propeller = instance.getBone("move_propeller");
      if (propeller != null) {
         propeller.rotation.rotateZ(-Mth.lerp(partialTicks, entity.getPropellerRotO(), entity.getPropellerRot()));
      }
   }
}
