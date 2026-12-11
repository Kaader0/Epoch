package com.redabysslucia.dragonrise_reforge.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.redabysslucia.dragonrise_reforge.entities.atmg.HJ8Entity;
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
public class HJ8Overlay implements Layer {
   public static final String ID = "superbwarfare_hj8";
   private static final ResourceLocation SPYGLASS = Mod.loc("textures/overlay/spyglass/spyglass.png");
   private static float scopeScale = 1.0F;

   public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      Minecraft mc = Minecraft.getInstance();
      PoseStack poseStack = guiGraphics.pose();
      Player player = mc.player;
      if (player != null) {
         if (!(player.getVehicle() instanceof HJ8Entity) || !ClientEventHandler.zoomVehicle && mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            scopeScale = 1.0F;
         } else {
            poseStack.pushPose();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            float deltaFrame = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
            scopeScale = (float)Mth.lerp(0.5F * deltaFrame, scopeScale, 1.35F + 0.2F * ClientEventHandler.firePosTimer);
            int screenWidth = guiGraphics.guiWidth();
            int screenHeight = guiGraphics.guiHeight();
            float f = Math.min(screenWidth, screenHeight);
            float f1 = Math.min(screenWidth / f, screenHeight / f) * scopeScale;
            float i = Mth.floor(f * f1);
            float j = Mth.floor(f * f1);
            float k = (screenWidth - i) / 2.0F;
            float l = (screenHeight - j) / 2.0F;
            float w = i * 21.0F / 9.0F;
            RenderHelper.preciseBlit(guiGraphics, SPYGLASS, k - 2.0F * w / 7.0F, l, 0.0F, 0.0F, w, j, w, j);
            poseStack.popPose();
         }
      }
   }
}
