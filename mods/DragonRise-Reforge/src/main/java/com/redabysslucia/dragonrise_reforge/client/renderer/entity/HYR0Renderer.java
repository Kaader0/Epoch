package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneDefinition;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.client.renderer.entity.hyr0.HYR0TrackCurves;
import com.redabysslucia.dragonrise_reforge.entities.HYR0Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;

public class HYR0Renderer extends GeoVehicleRenderer<HYR0Entity> {
   private static final float TRACK_DIRECTION = -1.0F;
   private static final float LINK_ROT_SIGN = 1.0F;
   private static final float WHEEL_SPIN_SCALE = 1.5F;
   private static final float DRIVE_WHEEL_RADIUS = 8.64F;

   public HYR0Renderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(HYR0Entity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      HYR0Renderer.TrackBones bones = HYR0Renderer.TrackBones.get(instance);
      if (bones != null) {
         boolean tree = entity.isTree();
         bones.setVisible(!tree);
         if (!tree) {
            float leftPhase = -1.5F * this.getLeftWheelRot() * 8.64F;
            float rightPhase = -1.5F * this.getRightWheelRot() * 8.64F;
            this.driveLoop(
               bones.leftMov, bones.leftRot, 0, 21, 183.1515F, HYR0TrackCurves.FRONT_Y, HYR0TrackCurves.FRONT_Z, HYR0TrackCurves.FRONT_ROT, leftPhase
            );
            this.driveLoop(bones.leftMov, bones.leftRot, 21, 46, 226.8274F, HYR0TrackCurves.REAR_Y, HYR0TrackCurves.REAR_Z, HYR0TrackCurves.REAR_ROT, leftPhase);
            this.driveLoop(
               bones.rightMov, bones.rightRot, 0, 21, 183.1515F, HYR0TrackCurves.FRONT_Y, HYR0TrackCurves.FRONT_Z, HYR0TrackCurves.FRONT_ROT, rightPhase
            );
            this.driveLoop(
               bones.rightMov, bones.rightRot, 21, 46, 226.8274F, HYR0TrackCurves.REAR_Y, HYR0TrackCurves.REAR_Z, HYR0TrackCurves.REAR_ROT, rightPhase
            );
         }
      }
   }

   private void driveLoop(
      BoneState[] movBones, BoneState[] rotBones, int from, int to, float loopLength, float[] curveY, float[] curveZ, float[] curveRot, float phase
   ) {
      int count = to - from;
      if (count > 0) {
         float pitch = loopLength / count;

         for (int k = 0; k < count; k++) {
            int index = from + k;
            if (index < movBones.length && movBones[index] != null) {
               float t = phase + pitch * k;
               t = (t % loopLength + loopLength) % loopLength;
               float u = t / loopLength * 200.0F;
               int i0 = (int)u;
               int i1 = Math.min(i0 + 1, 200);
               float f = u - i0;
               BoneState mov = movBones[index];
               float pivotY = 0.0F;
               float pivotZ = 0.0F;
               BoneDefinition definition = mov.definition();
               if (definition != null) {
                  pivotY = definition.pivotY() * 16.0F;
                  pivotZ = definition.pivotZ() * 16.0F;
               }

               mov.y = pivotY + Mth.lerp(f, curveY[i0], curveY[i1]);
               mov.z = pivotZ + Mth.lerp(f, curveZ[i0], curveZ[i1]);
               if (rotBones != null && index < rotBones.length && rotBones[index] != null) {
                  rotBones[index].rotation.rotationX(1.0F * Mth.lerp(f, curveRot[i0], curveRot[i1]) * (float) (Math.PI / 180.0));
               }
            }
         }
      }
   }

   private static final class TrackBones {
      private static VehicleModelInstance cachedInstance;
      private static HYR0Renderer.TrackBones cached;
      final BoneState[] leftMov = new BoneState[46];
      final BoneState[] rightMov = new BoneState[46];
      final BoneState[] leftRot = new BoneState[46];
      final BoneState[] rightRot = new BoneState[46];
      int found;

      static HYR0Renderer.TrackBones get(VehicleModelInstance instance) {
         if (instance == cachedInstance && cached != null) {
            return cached;
         } else {
            HYR0Renderer.TrackBones bones = new HYR0Renderer.TrackBones();

            for (int i = 0; i < 46; i++) {
               bones.leftMov[i] = instance.getBone("trackMovL" + i);
               bones.rightMov[i] = instance.getBone("trackMovR" + i);
               bones.leftRot[i] = instance.getBone("trackRotL" + i);
               bones.rightRot[i] = instance.getBone("trackRotR" + i);
               if (bones.leftMov[i] != null && bones.rightMov[i] != null) {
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

      void setVisible(boolean visible) {
         for (BoneState[] group : new BoneState[][]{this.leftMov, this.rightMov, this.leftRot, this.rightRot}) {
            for (BoneState bone : group) {
               if (bone != null) {
                  bone.visible = visible;
               }
            }
         }
      }
   }
}
