package com.redabysslucia.dragonrise_reforge.client.renderer.entity.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.redabysslucia.dragonrise_reforge.entities.special.StarShellEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class StarShellRenderer extends EntityRenderer<StarShellEntity> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/star_shell.png");

   public StarShellRenderer(Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(StarShellEntity entity) {
      return TEXTURE;
   }

   public void render(StarShellEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      poseStack.pushPose();
      poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
      float hover = entity.isHovering() ? 1.0F : 0.0F;
      float pulse = 1.0F + 0.05F * Mth.sin((entity.tickCount + partialTick) * 0.12F);
      float base = Mth.lerp(hover, 0.22F, 0.4F) * pulse;
      float scale = Mth.lerp(hover, 1.0F, 1.25F);
      this.drawLayer(buffer, poseStack, base * 3.6F * scale, 0.16F);
      this.drawLayer(buffer, poseStack, base * 2.1F * scale, 0.55F);
      this.drawLayer(buffer, poseStack, base * 1.0F * scale, 1.0F);
      poseStack.popPose();
   }

   private void drawLayer(MultiBufferSource buffer, PoseStack poseStack, float size, float alpha) {
      VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE, false));
      Matrix4f mat = poseStack.last().pose();
      float h = size * 0.5F;
      addQuadVertex(vc, mat, -h, -h, 0.0F, 1.0F, 1.0F, 1.0F, alpha, 0.0F, 1.0F);
      addQuadVertex(vc, mat, h, -h, 0.0F, 1.0F, 1.0F, 1.0F, alpha, 1.0F, 1.0F);
      addQuadVertex(vc, mat, h, h, 0.0F, 1.0F, 1.0F, 1.0F, alpha, 1.0F, 0.0F);
      addQuadVertex(vc, mat, -h, h, 0.0F, 1.0F, 1.0F, 1.0F, alpha, 0.0F, 0.0F);
   }

   private static void addQuadVertex(VertexConsumer vc, Matrix4f mat, float x, float y, float z, float r, float g, float b, float a, float u, float v) {
      vc.addVertex(mat, x, y, z).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(0.0F, 0.0F, 1.0F);
   }
}
