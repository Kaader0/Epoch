package com.redabysslucia.dragonrise_reforge.client.outline.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Pre;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class OutlineRenderer {
   private static final boolean OCULUS_LOADED = ModList.get().isLoaded("oculus");
   private static final boolean AR_LOADED = ModList.get().isLoaded("acceleratedrendering");
   private static OutlineFramebuffer maskFramebuffer;
   private static OutlineFramebuffer edgeFramebuffer;
   private static OutlineFramebuffer blurFramebuffer1;
   private static OutlineFramebuffer blurFramebuffer2;
   private static OutlineFramebuffer blackOutlineFramebuffer;
   private static OutlineShader maskShader;
   private static OutlineShader blurShader;
   private static OutlineShader applyShader;
   private static OutlineShader blackOutlineShader;
   private static int processedMaskTexture = 0;
   private static int quadVAO = -1;
   private static int quadVBO = -1;
   private static BufferBuilder maskBuffer = null;
   private static BufferSource maskBufferSource = null;
   private static ByteBuffer byteBuffer = null;
   private static int lastEntityCount = 0;
   private static int framesSinceLastCheck = 0;
   private static final int CHECK_INTERVAL = 5;
   private static boolean renderThisFrame = false;
   private static OutlineRenderer.RenderMode renderMode = OutlineRenderer.RenderMode.OFF;
   private static Predicate<Entity> outlinePredicate = entity -> entity instanceof LivingEntity;
   private static Function<Entity, Integer> colorProvider = null;
   private static float outlineR = 1.0F;
   private static float outlineG = 1.0F;
   private static float outlineB = 1.0F;
   private static float outlineA = 1.0F;
   private static boolean useColoredOutline = true;
   private static boolean useBlackOutline = true;

   public static void register() {
      NeoForge.EVENT_BUS.register(OutlineRenderer.class);
      System.out.println("OutlineRenderer registered to event bus");
   }

   public static void setRenderMode(OutlineRenderer.RenderMode mode) {
      renderMode = mode;
   }

   public static OutlineRenderer.RenderMode getRenderMode() {
      return renderMode;
   }

   public static void setOutlineColorProvider(Function<Entity, Integer> provider) {
      colorProvider = provider;
   }

   public static void setOutlinePredicate(Predicate<Entity> predicate) {
      outlinePredicate = predicate;
   }

   public static void setOutlineColor(float r, float g, float b, float a) {
      outlineR = r;
      outlineG = g;
      outlineB = b;
      outlineA = a;
   }

   public static void setUseColoredOutline(boolean use) {
      useColoredOutline = use;
   }

   public static boolean isUsingColoredOutline() {
      return useColoredOutline;
   }

   public static void setUseBlackOutline(boolean use) {
      useBlackOutline = use;
   }

   public static boolean isUsingBlackOutline() {
      return useBlackOutline;
   }

   public static void init() {
      Minecraft mc = Minecraft.getInstance();
      int width = mc.getWindow().getWidth();
      int height = mc.getWindow().getHeight();
      maskFramebuffer = new OutlineFramebuffer(width, height, true);
      edgeFramebuffer = new OutlineFramebuffer(width, height);
      blurFramebuffer1 = new OutlineFramebuffer(width, height);
      blurFramebuffer2 = new OutlineFramebuffer(width, height);
      blackOutlineFramebuffer = new OutlineFramebuffer(width, height);

      try {
         maskShader = new OutlineShader("mask");
         blurShader = new OutlineShader("blur");
         applyShader = new OutlineShader("apply");
         blackOutlineShader = new OutlineShader("black_outline");
      } catch (IOException var4) {
         var4.printStackTrace();
         throw new RuntimeException("Failed to load outline shaders", var4);
      }

      createQuadVAO();
      byteBuffer = ByteBuffer.allocateDirect(262144);
      maskBuffer = null;
      maskBufferSource = null;
   }

   private static void minimalStateReset() {
      GL20.glUseProgram(0);
      GlStateManager._glBindFramebuffer(36160, 0);

      for (int i = 0; i < 4; i++) {
         RenderSystem.activeTexture(33984 + i);
         GlStateManager._bindTexture(0);
      }

      RenderSystem.activeTexture(33984);
      RenderSystem.enableDepthTest();
      RenderSystem.depthFunc(515);
      RenderSystem.depthMask(true);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      GL30.glBindVertexArray(0);
   }

   private static void createQuadVAO() {
      quadVAO = GL30.glGenVertexArrays();
      quadVBO = GL30.glGenBuffers();
      float[] quadVertices = new float[]{
         -1.0F, 1.0F, 0.0F, 1.0F, -1.0F, -1.0F, 0.0F, 0.0F, 1.0F, -1.0F, 1.0F, 0.0F, -1.0F, 1.0F, 0.0F, 1.0F, 1.0F, -1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F
      };
      GL30.glBindVertexArray(quadVAO);
      GL30.glBindBuffer(34962, quadVBO);
      GL30.glBufferData(34962, quadVertices, 35044);
      GL30.glEnableVertexAttribArray(0);
      GL30.glVertexAttribPointer(0, 2, 5126, false, 16, 0L);
      GL30.glEnableVertexAttribArray(1);
      GL30.glVertexAttribPointer(1, 2, 5126, false, 16, 8L);
      GL30.glBindVertexArray(0);
   }

   public static void resize(int width, int height) {
      if (maskFramebuffer != null) {
         maskFramebuffer.resize(width, height);
         edgeFramebuffer.resize(width, height);
         blurFramebuffer1.resize(width, height);
         blurFramebuffer2.resize(width, height);
         blackOutlineFramebuffer.resize(width, height);
      }
   }

   public static void cleanup() {
      if (maskFramebuffer != null) {
         maskFramebuffer.destroy();
         edgeFramebuffer.destroy();
         blurFramebuffer1.destroy();
         blurFramebuffer2.destroy();
         blackOutlineFramebuffer.destroy();
         maskFramebuffer = null;
      }

      if (maskShader != null) {
         maskShader.close();
         blurShader.close();
         applyShader.close();
         blackOutlineShader.close();
         maskShader = null;
      }

      if (quadVAO != -1) {
         GL30.glDeleteVertexArrays(quadVAO);
         GL30.glDeleteBuffers(quadVBO);
         quadVAO = -1;
         quadVBO = -1;
      }
   }

   @SubscribeEvent
   public static void onRenderLevelStage(RenderLevelStageEvent event) {
      if (renderMode != OutlineRenderer.RenderMode.OFF) {
         if (!OCULUS_LOADED) {
            if (event.getStage() == Stage.AFTER_BLOCK_ENTITIES) {
               Minecraft mc = Minecraft.getInstance();
               boolean arDisabled = false;

               try {
                  BufferSource bufferSource = mc.renderBuffers().bufferSource();
                  bufferSource.endBatch();
                  if (AR_LOADED) {
                     arDisabled = false;
                  }

                  if (captureMobMasks(event.getPoseStack(), event.getProjectionMatrix())) {
                     renderThisFrame = true;
                  } else if (renderThisFrame) {
                     renderThisFrame = false;
                  }
               } catch (Exception var7) {
                  var7.printStackTrace();
               } finally {
                  if (arDisabled && AR_LOADED) {
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRenderScreenEffects(Pre event) {
      if (renderThisFrame) {
         drawOverlayToScreen();
         renderThisFrame = false;
      }
   }

   private static boolean captureMobMasks(PoseStack poseStack, Matrix4f projectionMatrix) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && maskFramebuffer != null) {
         int count = 0;
         framesSinceLastCheck++;
         if (framesSinceLastCheck >= 5) {
            for (Entity entity : mc.level.entitiesForRendering()) {
               if (outlinePredicate.test(entity)) {
                  count++;
                  EntityRenderer<? super Entity> renderer = mc.getEntityRenderDispatcher().getRenderer(entity);
                  if (renderer != null) {
                     System.out.println("captureMobMasks: found entity " + entity.getName() + " with renderer " + renderer.getClass().getName());
                  }
               }
            }

            lastEntityCount = count;
            framesSinceLastCheck = 0;
            System.out.println("captureMobMasks: found " + count + " entities to outline");
         } else {
            count = lastEntityCount;
         }

         if (count == 0) {
            System.out.println("captureMobMasks: no entities to outline");
            return false;
         } else if (!useColoredOutline && !useBlackOutline) {
            System.out.println("captureMobMasks: outline disabled");
            return false;
         } else {
            try {
               System.out.println("captureMobMasks: rendering entity masks");
               renderEntityMasks(poseStack, projectionMatrix);
               return true;
            } catch (Throwable var7) {
               var7.printStackTrace();
               return false;
            }
         }
      } else {
         System.out.println("captureMobMasks: level or framebuffer is null");
         return false;
      }
   }

   private static void drawOverlayToScreen() {
      try {
         RenderSystem.clearStencil(0);
         GL11.glClear(1024);
         Minecraft mc = Minecraft.getInstance();
         BufferSource bufferSource = mc.renderBuffers().bufferSource();
         bufferSource.endBatch();
         mc.getMainRenderTarget().bindWrite(false);
         extractEdges();
         applyBlur(true);
         applyBlur(false);
         if (useBlackOutline) {
            createBlackOutline();
         }

         compositeOutline();
      } catch (Exception var5) {
         var5.printStackTrace();
      } finally {
         minimalStateReset();
         Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
      }
   }

   private static void renderEntityMasks(PoseStack poseStack, Matrix4f projectionMatrix) {
      Minecraft mc = Minecraft.getInstance();
      int targetWidth = mc.getMainRenderTarget().width;
      int targetHeight = mc.getMainRenderTarget().height;
      if (maskFramebuffer.width != targetWidth || maskFramebuffer.height != targetHeight) {
         resize(targetWidth, targetHeight);
      }

      int mainFbo = mc.getMainRenderTarget().frameBufferId;
      GL30.glBindFramebuffer(36008, mainFbo);
      int depthType = GL30.glGetFramebufferAttachmentParameteri(36008, 36096, 36048);
      int depthId = GL30.glGetFramebufferAttachmentParameteri(36008, 36096, 36049);
      boolean canShareDepth = depthId != 0;
      if (canShareDepth) {
         maskFramebuffer.attachExternalDepth(depthType, depthId);
      } else {
         maskFramebuffer.restoreInternalDepth();
      }

      maskFramebuffer.bind();
      RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
      if (canShareDepth) {
         RenderSystem.clear(16384, false);
      } else {
         RenderSystem.clear(16640, false);
      }

      RenderSystem.enableDepthTest();
      RenderSystem.depthFunc(515);
      RenderSystem.depthMask(false);
      RenderSystem.colorMask(true, true, true, true);
      GL11.glDisable(2960);
      if (maskBufferSource == null) {
         maskBuffer = null;
         maskBufferSource = null;
      }

      boolean oldRenderShadows = (Boolean)mc.options.entityShadows().get();
      boolean oldRenderHitboxes = mc.getEntityRenderDispatcher().shouldRenderHitBoxes();
      mc.getEntityRenderDispatcher().setRenderShadow(false);
      mc.getEntityRenderDispatcher().setRenderHitBoxes(false);
      float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(true);
      int renderDistanceChunks = (Integer)mc.options.renderDistance().get();
      double renderDistanceBlocks = renderDistanceChunks * 16.0;
      FogType fogType = mc.gameRenderer.getMainCamera().getFluidInCamera();
      if (fogType == FogType.WATER || fogType == FogType.LAVA) {
         renderDistanceBlocks = Math.min(renderDistanceBlocks, 32.0);
      }

      double renderDistanceSquared = renderDistanceBlocks * renderDistanceBlocks;

      for (Entity entity : mc.level.entitiesForRendering()) {
         if (outlinePredicate.test(entity) && (entity != mc.player || mc.options.getCameraType() != CameraType.FIRST_PERSON)) {
            double lerpX = entity.xOld + (entity.getX() - entity.xOld) * partialTick;
            double lerpY = entity.yOld + (entity.getY() - entity.yOld) * partialTick;
            double lerpZ = entity.zOld + (entity.getZ() - entity.zOld) * partialTick;
            Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
            double dx = lerpX - cameraPos.x;
            double dy = lerpY - cameraPos.y;
            double dz = lerpZ - cameraPos.z;
            double distanceSquared = dx * dx + dy * dy + dz * dz;
            if (!(distanceSquared > renderDistanceSquared)) {
               if (colorProvider != null) {
                  int color = colorProvider.apply(entity);
                  float r = (color >> 16 & 0xFF) / 255.0F;
                  float g = (color >> 8 & 0xFF) / 255.0F;
                  float b = (color & 0xFF) / 255.0F;
                  float a = (color >> 24 & 0xFF) / 255.0F;
                  if (a == 0.0F) {
                     a = 1.0F;
                  }

                  RenderSystem.setShaderColor(r, g, b, a);
               } else {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               }

               EntityMaskRenderer.renderEntityMask(entity, lerpX, lerpY, lerpZ, partialTick, poseStack, projectionMatrix, maskBufferSource);
               if (colorProvider != null) {
                  maskBufferSource.endBatch();
               }
            }
         }
      }

      if (colorProvider == null) {
         maskBufferSource.endBatch();
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      mc.getEntityRenderDispatcher().setRenderShadow(oldRenderShadows);
      mc.getEntityRenderDispatcher().setRenderHitBoxes(oldRenderHitboxes);
      RenderSystem.depthMask(true);
      RenderSystem.depthFunc(515);
      maskFramebuffer.restoreInternalDepth();
      mc.getMainRenderTarget().bindWrite(false);
   }

   private static void extractEdges() {
      edgeFramebuffer.bind();
      RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
      RenderSystem.clear(16384, false);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      GL30.glBindVertexArray(quadVAO);
      maskShader.use();
      int sourceMaskTex = processedMaskTexture != 0 ? processedMaskTexture : maskFramebuffer.getColorTexture();
      maskShader.setTexture("DiffuseSampler", sourceMaskTex);
      maskShader.setUniform("InSize", maskFramebuffer.width, maskFramebuffer.height);
      maskShader.setUniform("OutSize", edgeFramebuffer.width, edgeFramebuffer.height);
      drawFullscreenQuad();
      blurFramebuffer1.bind();
      RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
      RenderSystem.clear(16384, false);
      applyShader.use();
      applyShader.setTexture("DiffuseSampler", edgeFramebuffer.getColorTexture());
      applyShader.setUniform("OutlineColor", 1.0F, 1.0F, 1.0F, 1.0F);
      applyShader.setUniform("UseSourceColor", 1);
      drawFullscreenQuad();
      Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
   }

   private static void applyBlur(boolean horizontal) {
      OutlineFramebuffer source = horizontal ? blurFramebuffer1 : blurFramebuffer2;
      OutlineFramebuffer target = horizontal ? blurFramebuffer2 : blurFramebuffer1;
      target.bind();
      RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
      RenderSystem.clear(16384, false);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableBlend();
      GL30.glBindVertexArray(quadVAO);
      blurShader.use();
      blurShader.setTexture("DiffuseSampler", source.getColorTexture());
      blurShader.setUniform("InSize", source.width, source.height);
      blurShader.setUniform("OutSize", target.width, target.height);
      blurShader.setUniform("BlurDir", horizontal ? 1.0F : 0.0F, horizontal ? 0.0F : 1.0F);
      blurShader.setUniform("Radius", 1.0F);
      drawFullscreenQuad();
      Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
   }

   private static void createBlackOutline() {
      blackOutlineFramebuffer.bind();
      RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
      RenderSystem.clear(16384, false);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableBlend();
      GL30.glBindVertexArray(quadVAO);
      blackOutlineShader.use();
      blackOutlineShader.setTexture("DiffuseSampler", edgeFramebuffer.getColorTexture());
      blackOutlineShader.setTexture("EntityMask", maskFramebuffer.getColorTexture());
      blackOutlineShader.setUniform("InSize", edgeFramebuffer.width, edgeFramebuffer.height);
      blackOutlineShader.setUniform("OutSize", blackOutlineFramebuffer.width, blackOutlineFramebuffer.height);
      blackOutlineShader.setUniform("Radius", 1.5F);
      drawFullscreenQuad();
      Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
   }

   private static void compositeOutline() {
      Minecraft mc = Minecraft.getInstance();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
      GL30.glBindVertexArray(quadVAO);
      int sourceMaskTex = processedMaskTexture != 0 ? processedMaskTexture : maskFramebuffer.getColorTexture();
      if (renderMode == OutlineRenderer.RenderMode.OUTLINE) {
         if (useBlackOutline) {
            applyShader.use();
            applyShader.setTexture("DiffuseSampler", blackOutlineFramebuffer.getColorTexture());
            applyShader.setUniform("OutlineColor", 0.0F, 0.0F, 0.0F, 1.0F);
            applyShader.setUniform("UseSourceColor", 0);
            drawFullscreenQuad();
         }

         if (useColoredOutline) {
            applyShader.use();
            applyShader.setTexture("DiffuseSampler", blurFramebuffer1.getColorTexture());
            applyShader.setUniform("OutlineColor", outlineR, outlineG, outlineB, outlineA);
            if (colorProvider != null) {
               applyShader.setUniform("UseSourceColor", 1);
            } else {
               applyShader.setUniform("UseSourceColor", 0);
            }

            drawFullscreenQuad();
         }
      } else if (renderMode == OutlineRenderer.RenderMode.OVERLAY) {
         applyShader.use();
         applyShader.setTexture("DiffuseSampler", sourceMaskTex);
         applyShader.setUniform("OutlineColor", outlineR, outlineG, outlineB, outlineA);
         if (colorProvider != null) {
            applyShader.setUniform("UseSourceColor", 1);
         } else {
            applyShader.setUniform("UseSourceColor", 0);
         }

         drawFullscreenQuad();
      }

      processedMaskTexture = 0;
      RenderSystem.disableBlend();
   }

   private static void drawFullscreenQuad() {
      GL30.glBindVertexArray(quadVAO);
      GL30.glDrawArrays(4, 0, 6);
   }

   public static enum RenderMode {
      OFF,
      OUTLINE,
      OVERLAY;
   }
}
