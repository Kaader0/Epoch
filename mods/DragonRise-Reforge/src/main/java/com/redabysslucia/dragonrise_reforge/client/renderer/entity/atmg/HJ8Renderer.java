package com.redabysslucia.dragonrise_reforge.client.renderer.entity.atmg;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.atmg.HJ8Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class HJ8Renderer extends GeoVehicleRenderer<HJ8Entity> {
   public HJ8Renderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(HJ8Entity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      GunData gunData = entity.getGunData("Missile");
      boolean hasRound = gunData != null && gunData.ammo.get() > 0;
      BoneState missile = instance.getBone("move_missile");
      if (missile != null) {
         missile.visible = hasRound && entity.roundState() == 1;
      }
   }
}
