package com.redabysslucia.dragonrise_reforge.client.renderer.entity.special;

import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.redabysslucia.dragonrise_reforge.entities.special.ClusterChargeEntity;
import com.redabysslucia.dragonrise_reforge.resource.model.ProjectileModelReloadListener;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class ClusterChargeRenderer extends EntityRenderer<ClusterChargeEntity> {
   private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(
      "dragonrise_reforge", "models/bedrock/projectile/cluster_charge.geo.json"
   );
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/bedrock/projectile/cluster_charge.png");

   public ClusterChargeRenderer(Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(ClusterChargeEntity entity) {
      return TEXTURE;
   }

   public void render(ClusterChargeEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      BedrockModel model = ProjectileModelReloadListener.INSTANCE.getModel(MODEL);
      if (model != null) {
         poseStack.pushPose();
         Direction direction = entity.getDirection();
         if (direction == Direction.UP) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
         } else if (direction == Direction.DOWN) {
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
         } else {
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.YN.rotationDegrees(direction.toYRot() + 180.0F));
            if (direction == Direction.EAST || direction == Direction.WEST) {
               poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            }
         }

         if (!entity.isFacingLeft()) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
         }

         model.renderToBuffer(
            poseStack, buffer, RenderType.entityCutout(TEXTURE), BedrockModelRenderTypes.polyMeshCutout(TEXTURE), packedLight, OverlayTexture.NO_OVERLAY
         );
         poseStack.popPose();
      }
   }
}
