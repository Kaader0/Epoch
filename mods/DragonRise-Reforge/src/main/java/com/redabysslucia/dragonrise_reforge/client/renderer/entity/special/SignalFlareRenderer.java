package com.redabysslucia.dragonrise_reforge.client.renderer.entity.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.redabysslucia.dragonrise_reforge.entities.special.SignalFlareEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class SignalFlareRenderer extends EntityRenderer<SignalFlareEntity> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/item/signal_flare.png");
   private static final float SIZE = 0.5F;
   private static final float LIFT = 0.3F;

   public SignalFlareRenderer(Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(SignalFlareEntity entity) {
      return TEXTURE;
   }

   public void render(SignalFlareEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      poseStack.pushPose();
      poseStack.translate(0.0, 0.3F, 0.0);
      poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
      VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
      Matrix4f mat = poseStack.last().pose();
      float h = 0.25F;
      addQuadVertex(vertexConsumer, mat, -h, -h, 0.0F, 0.0F, 1.0F, packedLight);
      addQuadVertex(vertexConsumer, mat, h, -h, 0.0F, 1.0F, 1.0F, packedLight);
      addQuadVertex(vertexConsumer, mat, h, h, 0.0F, 1.0F, 0.0F, packedLight);
      addQuadVertex(vertexConsumer, mat, -h, h, 0.0F, 0.0F, 0.0F, packedLight);
      poseStack.popPose();
   }

   private static void addQuadVertex(VertexConsumer vc, Matrix4f mat, float x, float y, float z, float u, float v, int packedLight) {
      vc.addVertex(mat, x, y, z)
         .setColor(1.0F, 1.0F, 1.0F, 1.0F)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(packedLight)
         .setNormal(0.0F, 0.0F, 1.0F);
   }
}
