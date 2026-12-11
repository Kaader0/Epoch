package com.redabysslucia.dragonrise_reforge.client.overlay;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.utils.IVehicleBackground;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VehicleBackgroundOverlay implements Layer {
   public static final String ID = "dragonrise_reforge_vehicle_background";
   private float scopeScale = 1.0F;

   public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null) {
         if (mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            if (!player.isSpectator()) {
               if (player.getVehicle() instanceof IVehicleBackground vehicle && vehicle.shouldRenderBackground()) {
                  ResourceLocation texture = vehicle.getBackgroundTexture();
                  if (texture == null) {
                     return;
                  }

                  PoseStack poseStack = guiGraphics.pose();
                  poseStack.pushPose();
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.enableBlend();
                  RenderSystem.setShader(GameRenderer::getPositionTexShader);
                  RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  this.scopeScale = Mth.lerp(0.5F * deltaTracker.getRealtimeDeltaTicks(), this.scopeScale, 1.35F);
                  float f = Math.min(guiGraphics.guiWidth(), guiGraphics.guiHeight());
                  float f1 = Math.min(guiGraphics.guiWidth() / f, guiGraphics.guiHeight() / f) * this.scopeScale;
                  float i = Mth.floor(f * f1);
                  float j = Mth.floor(f * f1);
                  float k = (guiGraphics.guiWidth() - i) / 2.0F;
                  float l = (guiGraphics.guiHeight() - j) / 2.0F;
                  float w = i * 21.0F / 9.0F;
                  RenderHelper.preciseBlit(guiGraphics, texture, k - 2.0F * w / 7.0F, l, 0.0F, 0.0F, w, j, w, j);
                  poseStack.popPose();
               } else {
                  this.scopeScale = 1.0F;
               }
            }
         }
      }
   }
}
