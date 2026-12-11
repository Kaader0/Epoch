package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance;
import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.IkLocustEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;

public class IkLocustRenderer extends GeoVehicleRenderer<IkLocustEntity> {
   private static final double FULL_SPEED = 1.6666666666666667;
   private static final double DIFF_SPEED_LIMIT = 1.1111111111111112;
   private static final float MAX_TILT = 90.0F;
   private static final float DIFF_MAX = 10.0F;
   private static final float YAW_RATE_FULL = 0.5F;
   private static final float ROLL_ANGLE_FULL = 30.0F;
   private float prevLeft;
   private float prevRight;
   private int prevTick = -1;

   public IkLocustRenderer(Context renderManager) {
      super(renderManager);
   }

   public void transformCustomModelPart(IkLocustEntity entity, VehicleModelInstance instance, PoseStack poseStack, float entityYaw, float partialTicks) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks);
      if (!entity.isWreck()) {
         double speed = entity.getDeltaMovement().length();
         float base = 90.0F * (1.0F - Mth.clamp((float)(speed / 1.6666666666666667), 0.0F, 1.0F));
         float yawRate = entity.getYRot() - entity.yRotO;
         float yawSpeedFactor = 1.0F - Mth.clamp((float)(speed / 1.1111111111111112), 0.0F, 1.0F);
         float yawRateFactor = Mth.clamp(Math.abs(yawRate) / 0.5F, 0.0F, 1.0F);
         float yawDiff = 10.0F * yawSpeedFactor * yawRateFactor;
         float yawLeft = yawRate < 0.0F ? yawDiff : -yawDiff;
         float yawRight = yawRate < 0.0F ? -yawDiff : yawDiff;
         float rollAngle = entity.getRoll();
         float rollDiff = 0.0F;
         if (speed > 1.1111111111111112) {
            rollDiff = 10.0F * Mth.clamp(Math.abs(rollAngle) / 30.0F, 0.0F, 1.0F);
         }

         float rollLeft = rollAngle < 0.0F ? -rollDiff : rollDiff;
         float rollRight = rollAngle < 0.0F ? rollDiff : -rollDiff;
         float leftAngle = base + yawLeft + rollLeft;
         float rightAngle = base + yawRight + rollRight;
         int tick = entity.tickCount;
         if (tick != this.prevTick) {
            this.prevLeft = leftAngle;
            this.prevRight = rightAngle;
            this.prevTick = tick;
         }

         float renderLeft = Mth.lerp(partialTicks, this.prevLeft, leftAngle);
         float renderRight = Mth.lerp(partialTicks, this.prevRight, rightAngle);
         BoneState enginLeft = instance.getBone("move_enginLeft");
         if (enginLeft != null) {
            enginLeft.rotation.rotateX(renderLeft * (float) (Math.PI / 180.0));
         }

         BoneState enginRight = instance.getBone("move_enginRight");
         if (enginRight != null) {
            enginRight.rotation.rotateX(renderRight * (float) (Math.PI / 180.0));
         }
      }
   }
}
