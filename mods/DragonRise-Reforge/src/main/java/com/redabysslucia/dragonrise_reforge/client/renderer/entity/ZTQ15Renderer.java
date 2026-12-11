package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneDefinition;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.client.renderer.entity.ztq15.ZTQ15TrackCurves;
import com.redabysslucia.dragonrise_reforge.entities.ZTQ15Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;

public class ZTQ15Renderer extends GeoVehicleRenderer<ZTQ15Entity> {
   private static final float TRACK_DIRECTION = -1.0F;
   private static final float LINK_ROT_SIGN = 1.0F;
   private static final float WHEEL_SPIN_SCALE = 1.5F;
   private static final float ROAD_WHEEL_RADIUS = 4.135F;

   public ZTQ15Renderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(ZTQ15Entity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      ZTQ15Renderer.TrackBones bones = ZTQ15Renderer.TrackBones.get(instance);
      if (bones != null) {
         float leftPhase = -1.5F * this.getLeftWheelRot() * 4.135F;
         float rightPhase = -1.5F * this.getRightWheelRot() * 4.135F;
         this.drive(bones.leftMov, bones.leftRot, 53, leftPhase);
         this.drive(bones.rightMov, bones.rightRot, 54, rightPhase);
      }
   }

   private void drive(BoneState[] movBones, BoneState[] rotBones, int count, float phase) {
      float loopLength = 230.8107F;
      float pitch = loopLength / count;

      for (int k = 0; k < count; k++) {
         if (k < movBones.length && movBones[k] != null) {
            float t = phase + pitch * k;
            t = (t % loopLength + loopLength) % loopLength;
            float u = t / loopLength * 200.0F;
            int i0 = (int)u;
            int i1 = Math.min(i0 + 1, 200);
            float f = u - i0;
            BoneState mov = movBones[k];
            float pivotY = 0.0F;
            float pivotZ = 0.0F;
            BoneDefinition definition = mov.definition();
            if (definition != null) {
               pivotY = definition.pivotY() * 16.0F;
               pivotZ = definition.pivotZ() * 16.0F;
            }

            mov.y = pivotY + Mth.lerp(f, ZTQ15TrackCurves.Y[i0], ZTQ15TrackCurves.Y[i1]);
            mov.z = pivotZ + Mth.lerp(f, ZTQ15TrackCurves.Z[i0], ZTQ15TrackCurves.Z[i1]);
            if (rotBones != null && k < rotBones.length && rotBones[k] != null) {
               rotBones[k].rotation.rotationX(1.0F * Mth.lerp(f, ZTQ15TrackCurves.ROT[i0], ZTQ15TrackCurves.ROT[i1]) * (float) (Math.PI / 180.0));
            }
         }
      }
   }

   private static final class TrackBones {
      private static VehicleModelInstance cachedInstance;
      private static ZTQ15Renderer.TrackBones cached;
      final BoneState[] leftMov = new BoneState[53];
      final BoneState[] rightMov = new BoneState[54];
      final BoneState[] leftRot = new BoneState[53];
      final BoneState[] rightRot = new BoneState[54];
      int found;

      static ZTQ15Renderer.TrackBones get(VehicleModelInstance instance) {
         if (instance == cachedInstance && cached != null) {
            return cached;
         } else {
            ZTQ15Renderer.TrackBones bones = new ZTQ15Renderer.TrackBones();

            for (int k = 0; k < bones.leftMov.length; k++) {
               int id = 1 + k;
               bones.leftMov[k] = instance.getBone("trackMovL" + id);
               bones.leftRot[k] = instance.getBone("trackRotL" + id);
               if (bones.leftMov[k] != null) {
                  bones.found++;
               }
            }

            for (int kx = 0; kx < bones.rightMov.length; kx++) {
               int id = 0 + kx;
               bones.rightMov[kx] = instance.getBone("trackMovR" + id);
               bones.rightRot[kx] = instance.getBone("trackRotR" + id);
               if (bones.rightMov[kx] != null) {
                  bones.found++;
               }
            }

            if (bones.found == 0) {
               return null;
            } else {
               cachedInstance = instance;
               cached = bones;
               return bones;
            }
         }
      }
   }
}
