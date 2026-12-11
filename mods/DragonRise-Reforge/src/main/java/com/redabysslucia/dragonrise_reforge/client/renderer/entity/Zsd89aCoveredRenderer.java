package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneDefinition;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.client.renderer.entity.zsd89a.Zsd89aTrackCurves;
import com.redabysslucia.dragonrise_reforge.entities.Zsd89aCoveredEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;

public class Zsd89aCoveredRenderer extends GeoVehicleRenderer<Zsd89aCoveredEntity> {
   private static final float TRACK_DIRECTION = -1.0F;
   private static final float LINK_ROT_SIGN = 1.0F;
   private static final float WHEEL_SPIN_SCALE = 1.5F;
   private static final float ROAD_WHEEL_RADIUS = 5.48F;

   public Zsd89aCoveredRenderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(Zsd89aCoveredEntity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      Zsd89aCoveredRenderer.TrackBones bones = Zsd89aCoveredRenderer.TrackBones.get(instance);
      if (bones != null) {
         float leftPhase = -1.5F * this.getLeftWheelRot() * 5.48F;
         float rightPhase = -1.5F * this.getRightWheelRot() * 5.48F;
         this.drive(bones.leftMov, bones.leftRot, 56, leftPhase);
         this.drive(bones.rightMov, bones.rightRot, 57, rightPhase);
      }
   }

   private void drive(BoneState[] movBones, BoneState[] rotBones, int count, float phase) {
      float loopLength = 227.9195F;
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

            mov.y = pivotY + Mth.lerp(f, Zsd89aTrackCurves.Y[i0], Zsd89aTrackCurves.Y[i1]);
            mov.z = pivotZ + Mth.lerp(f, Zsd89aTrackCurves.Z[i0], Zsd89aTrackCurves.Z[i1]);
            if (rotBones != null && k < rotBones.length && rotBones[k] != null) {
               rotBones[k].rotation.rotationX(1.0F * Mth.lerp(f, Zsd89aTrackCurves.ROT[i0], Zsd89aTrackCurves.ROT[i1]) * (float) (Math.PI / 180.0));
            }
         }
      }
   }

   private static final class TrackBones {
      private static VehicleModelInstance cachedInstance;
      private static Zsd89aCoveredRenderer.TrackBones cached;
      final BoneState[] leftMov = new BoneState[56];
      final BoneState[] rightMov = new BoneState[57];
      final BoneState[] leftRot = new BoneState[56];
      final BoneState[] rightRot = new BoneState[57];
      int found;

      static Zsd89aCoveredRenderer.TrackBones get(VehicleModelInstance instance) {
         if (instance == cachedInstance && cached != null) {
            return cached;
         } else {
            Zsd89aCoveredRenderer.TrackBones bones = new Zsd89aCoveredRenderer.TrackBones();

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
