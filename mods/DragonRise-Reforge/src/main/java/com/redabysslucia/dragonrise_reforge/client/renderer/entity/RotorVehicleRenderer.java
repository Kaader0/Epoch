package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;

public class RotorVehicleRenderer<T extends VehicleEntity> extends GeoVehicleRenderer<T> {
   public RotorVehicleRenderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(T entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      if (!entity.isWreck()) {
         float rot = Mth.lerp(partialTicks, entity.getPropellerRotO(), entity.getPropellerRot());
         BoneState p0 = instance.getBone("move_propeller0");
         BoneState p1 = instance.getBone("move_propeller1");
         if (p0 != null && p1 != null) {
            p0.rotation.rotateY(-rot);
            p1.rotation.rotateY(rot);
         } else if (instance.getBone("move_propeller3") != null) {
            rotateZ(instance, "move_propeller1", rot);
            rotateZ(instance, "move_propeller2", rot);
            rotateZ(instance, "move_propeller3", rot);
            rotateZ(instance, "move_propeller4", rot);
         } else {
            BoneState propeller = instance.getBone("move_propeller");
            if (propeller != null) {
               propeller.rotation.rotateY(-rot);
            }

            BoneState tail = instance.getBone("move_tailPropeller");
            if (tail == null) {
               tail = instance.getBone("move_tailpropeller");
            }

            if (tail != null) {
               tail.rotation.rotateX(6.0F * rot);
            } else {
               BoneState p2 = instance.getBone("move_propeller2");
               if (p2 != null) {
                  p2.rotation.rotateY(rot);
               }
            }
         }
      }
   }

   private static void rotateZ(VehicleModelInstance instance, String boneName, float angle) {
      BoneState bone = instance.getBone(boneName);
      if (bone != null) {
         bone.rotation.rotateZ(angle);
      }
   }
}
