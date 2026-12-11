package com.redabysslucia.dragonrise_reforge.client.outline.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL30;

public class OutlineFramebuffer {
   public int width;
   public int height;
   private int fboId;
   private int colorTexture;
   private int depthRenderbuffer = 0;
   private int depthTexture = 0;
   private final boolean useDepthTexture;

   public OutlineFramebuffer(int width, int height) {
      this(width, height, false);
   }

   public OutlineFramebuffer(int width, int height, boolean useDepthTexture) {
      this.width = width;
      this.height = height;
      this.useDepthTexture = useDepthTexture;
      this.create();
   }

   private void create() {
      RenderSystem.assertOnRenderThreadOrInit();
      this.fboId = GlStateManager.glGenFramebuffers();
      this.colorTexture = GL30.glGenTextures();
      GlStateManager._bindTexture(this.colorTexture);
      GL30.glTexImage2D(3553, 0, 32856, this.width, this.height, 0, 6408, 5121, 0L);
      GL30.glTexParameteri(3553, 10241, 9729);
      GL30.glTexParameteri(3553, 10240, 9729);
      GL30.glTexParameteri(3553, 10242, 33071);
      GL30.glTexParameteri(3553, 10243, 33071);
      GlStateManager._glBindFramebuffer(36160, this.fboId);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, this.colorTexture, 0);
      this.depthRenderbuffer = GL30.glGenRenderbuffers();
      GL30.glBindRenderbuffer(36161, this.depthRenderbuffer);
      GL30.glRenderbufferStorage(36161, 35056, this.width, this.height);
      GL30.glFramebufferRenderbuffer(36160, 33306, 36161, this.depthRenderbuffer);
      int status = GL30.glCheckFramebufferStatus(36160);
      if (status != 36053) {
         throw new RuntimeException("Framebuffer is not complete: " + status);
      } else {
         GlStateManager._glBindFramebuffer(36160, 0);
      }
   }

   public void attachExternalDepth(int type, int id) {
      GlStateManager._glBindFramebuffer(36160, this.fboId);
      GL30.glFramebufferRenderbuffer(36160, 33306, 36161, 0);
      GL30.glFramebufferTexture2D(36160, 33306, 3553, 0, 0);
      GL30.glFramebufferRenderbuffer(36160, 36096, 36161, 0);
      GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
      if (type == 36161) {
         GL30.glFramebufferRenderbuffer(36160, 36096, 36161, id);
      } else if (type == 5890) {
         GL30.glFramebufferTexture2D(36160, 36096, 3553, id, 0);
      }

      GlStateManager._glBindFramebuffer(36160, 0);
   }

   public void restoreInternalDepth() {
      GlStateManager._glBindFramebuffer(36160, this.fboId);
      if (this.depthRenderbuffer != 0) {
         GL30.glFramebufferRenderbuffer(36160, 33306, 36161, this.depthRenderbuffer);
      }

      GlStateManager._glBindFramebuffer(36160, 0);
   }

   public void bind() {
      RenderSystem.assertOnRenderThreadOrInit();
      GlStateManager._glBindFramebuffer(36160, this.fboId);
      GlStateManager._viewport(0, 0, this.width, this.height);
   }

   public void resize(int newWidth, int newHeight) {
      if (newWidth != this.width || newHeight != this.height) {
         this.destroy();
         this.width = newWidth;
         this.height = newHeight;
         this.create();
      }
   }

   public void destroy() {
      RenderSystem.assertOnRenderThreadOrInit();
      if (this.fboId != 0) {
         GlStateManager._glDeleteFramebuffers(this.fboId);
      }

      if (this.colorTexture != 0) {
         GlStateManager._deleteTexture(this.colorTexture);
      }

      if (this.depthRenderbuffer != 0) {
         GL30.glDeleteRenderbuffers(this.depthRenderbuffer);
      }

      if (this.depthTexture != 0) {
         GL30.glDeleteTextures(this.depthTexture);
      }

      this.fboId = 0;
      this.colorTexture = 0;
      this.depthRenderbuffer = 0;
      this.depthTexture = 0;
   }

   public int getColorTexture() {
      return this.colorTexture;
   }

   public int getDepthTexture() {
      return this.depthTexture;
   }

   public int getFboId() {
      return this.fboId;
   }
}
