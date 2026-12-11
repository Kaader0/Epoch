package com.redabysslucia.dragonrise_reforge.client.outline.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class EntityMaskRenderer {
   public static void renderEntityMask(
      Entity entity, double lerpX, double lerpY, double lerpZ, float partialTick, PoseStack poseStack, Matrix4f projectionMatrix, BufferSource maskBufferSource
   ) {
      Minecraft mc = Minecraft.getInstance();
      EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
      EntityRenderer<? super Entity> renderer = dispatcher.getRenderer(entity);
      if (renderer != null) {
         System.out.println("Rendering entity mask for " + entity.getName() + ", renderer: " + renderer.getClass().getName());
         Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
         double x = lerpX - cameraPos.x;
         double y = lerpY - cameraPos.y;
         double z = lerpZ - cameraPos.z;
         poseStack.pushPose();
         poseStack.translate(x, y, z);

         try {
            float lerpYaw = entity.yRotO + (entity.getYRot() - entity.yRotO) * partialTick;
            System.out.println("Calling renderer.render for " + entity.getName());
            renderer.render(entity, lerpYaw, partialTick, poseStack, maskBufferSource, 15728880);
            System.out.println("Successfully rendered entity mask for " + entity.getName());
         } catch (Exception var25) {
            System.out.println("Error rendering entity mask for " + entity.getName() + ": " + var25.getMessage());
            var25.printStackTrace();
         } finally {
            poseStack.popPose();
         }
      } else {
         System.out.println("No renderer found for entity: " + entity.getName());
      }
   }
}
