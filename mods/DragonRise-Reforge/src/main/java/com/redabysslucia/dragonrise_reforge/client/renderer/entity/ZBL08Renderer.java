package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.ZBL08Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class ZBL08Renderer extends GeoVehicleRenderer<ZBL08Entity> {
   public ZBL08Renderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(ZBL08Entity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      boolean show3 = false;
      boolean show4 = false;
      GunData gunData = entity.getGunData("Missile");
      if (gunData != null) {
         int ammo = gunData.ammo.get();
         show3 = ammo >= 1;
         show4 = ammo >= 2;
      }

      BoneState missile3 = instance.getBone("move_missile3");
      if (missile3 != null) {
         missile3.visible = show3;
      }

      BoneState missile4 = instance.getBone("move_missile4");
      if (missile4 != null) {
         missile4.visible = show4;
      }
   }
}
