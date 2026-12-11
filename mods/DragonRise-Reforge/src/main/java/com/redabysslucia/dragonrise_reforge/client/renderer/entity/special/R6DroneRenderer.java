package com.redabysslucia.dragonrise_reforge.client.renderer.entity.special;

import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.redabysslucia.dragonrise_reforge.entities.special.AttackDroneEntity;
import com.redabysslucia.dragonrise_reforge.entities.special.R6DroneEntity;
import com.redabysslucia.dragonrise_reforge.resource.model.EntityModelReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class R6DroneRenderer extends EntityRenderer<R6DroneEntity> {
   private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "models/bedrock/entity/r6_drone.geo.json");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/r6_drone.png");
   private static final ResourceLocation ATTACK_MODEL = ResourceLocation.fromNamespaceAndPath(
      "dragonrise_reforge", "models/bedrock/entity/attack_drone.geo.json"
   );
   private static final ResourceLocation ATTACK_TEXTURE = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/attack_drone.png");

   public R6DroneRenderer(Context context) {
      super(context);
   }

   private static boolean isAttack(R6DroneEntity entity) {
      return entity instanceof AttackDroneEntity;
   }

   private static boolean isLocallyControlled(R6DroneEntity entity) {
      LocalPlayer local = Minecraft.getInstance().player;
      return local == null ? false : entity.getController() == local && entity.isMonitorControlling(local);
   }

   public ResourceLocation getTextureLocation(R6DroneEntity entity) {
      return isAttack(entity) ? ATTACK_TEXTURE : TEXTURE;
   }

   public void render(R6DroneEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      boolean attack = isAttack(entity);
      ResourceLocation modelLoc = attack ? ATTACK_MODEL : MODEL;
      ResourceLocation texture = attack ? ATTACK_TEXTURE : TEXTURE;
      BedrockModel model = EntityModelReloadListener.INSTANCE.getModel(modelLoc);
      if (model != null) {
         boolean localControlling = isLocallyControlled(entity);
         if (!localControlling) {
            entity.resetSmoothState();
         }

         poseStack.pushPose();
         Vec3 smooth = entity.getSmoothPositionOrNull();
         Vec3 spline = smooth != null ? smooth : entity.getRenderPosition(partialTick);
         double lx = Mth.lerp(partialTick, entity.xOld, entity.getX());
         double ly = Mth.lerp(partialTick, entity.yOld, entity.getY());
         double lz = Mth.lerp(partialTick, entity.zOld, entity.getZ());
         poseStack.translate(spline.x - lx, spline.y - ly, spline.z - lz);
         float bodyYaw;
         float bodyXRot;
         if (localControlling) {
            LocalPlayer local = Minecraft.getInstance().player;
            bodyYaw = local.getYRot();
            bodyXRot = local.getXRot();
         } else {
            bodyYaw = entity.getRenderYaw(partialTick);
            bodyXRot = entity.getRenderPitch(partialTick);
         }

         poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
         poseStack.mulPose(Axis.XP.rotationDegrees(-bodyXRot));
         poseStack.translate(0.0, -0.06, 0.0);
         model.renderToBuffer(
            poseStack, buffer, RenderType.entityCutout(texture), BedrockModelRenderTypes.polyMeshCutout(texture), packedLight, OverlayTexture.NO_OVERLAY
         );
         poseStack.popPose();
      }
   }
}
