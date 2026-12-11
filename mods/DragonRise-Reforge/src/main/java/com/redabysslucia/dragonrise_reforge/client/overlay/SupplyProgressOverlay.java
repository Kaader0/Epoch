package com.redabysslucia.dragonrise_reforge.client.overlay;

import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.redabysslucia.dragonrise_reforge.entities.AmmoSupplyStationEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SupplyProgressOverlay implements Layer {
   public static final String ID = "dragonrise_reforge_supply_progress";
   private static final float OUTER_RADIUS = 12.0F;
   private static final float INNER_RADIUS = 10.0F;
   private static final int RING_SEGMENTS = 64;

   public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         float progress = this.getNearbySupplyProgress(mc);
         if (!(progress <= 0.0F)) {
            float centerX = guiGraphics.guiWidth() / 2.0F;
            float centerY = guiGraphics.guiHeight() / 2.0F;
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            this.drawShadowRing(centerX, centerY);
            this.drawProgressArc(centerX, centerY, progress);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
         }
      }
   }

   private float getNearbySupplyProgress(Minecraft mc) {
      Entity vehicle = mc.player.getVehicle();
      if (!(vehicle instanceof GeoVehicleEntity)) {
         return 0.0F;
      } else {
         AABB searchBox = mc.player.getBoundingBox().inflate(64.0);

         for (Entity entity : mc.level.getEntities(mc.player, searchBox, e -> e instanceof AmmoSupplyStationEntity)) {
            AmmoSupplyStationEntity station = (AmmoSupplyStationEntity)entity;
            if (station.isCharging() && station.distanceToSqr(vehicle) <= station.getSupplyRange() * station.getSupplyRange()) {
               return station.getSupplyProgress();
            }
         }

         return 0.0F;
      }
   }

   private void drawShadowRing(float cx, float cy) {
   }

   private void drawProgressArc(float cx, float cy, float progress) {
   }
}
