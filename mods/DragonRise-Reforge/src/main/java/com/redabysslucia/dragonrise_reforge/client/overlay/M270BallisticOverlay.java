package com.redabysslucia.dragonrise_reforge.client.overlay;

import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.redabysslucia.dragonrise_reforge.entities.M270Entity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class M270BallisticOverlay implements Layer {
   public static final String ID = "superbwarfare_m270_ballistic";

   public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null) {
         if (player.getVehicle() instanceof M270Entity m270) {
            double var22 = -m270.getTurretXRot();
            Vec3 lookVec = m270.getLookAngle();
            float vehicleYaw = (float)Math.toDegrees(Math.atan2(-lookVec.x, lookVec.z));
            float turretWorldYaw = vehicleYaw + m270.getTurretYRot();
            float worldAzimuth = (turretWorldYaw + 180.0F) % 360.0F;
            if (worldAzimuth < 0.0F) {
               worldAzimuth += 360.0F;
            }

            double velocity = m270.getProjectileVelocity(0);
            double gravity = m270.getProjectileGravity(0);
            double range = gravity > 0.0 && velocity > 0.0 && var22 > 0.0 ? RangeTool.getRange(var22, velocity, gravity) : 0.0;
            int x = 5;
            int y = guiGraphics.guiHeight() / 2 - 20;
            int color = -22016;
            guiGraphics.drawString(mc.font, Component.literal("仰角: " + FormatTool.format1D(var22, "°")), x, y, color, false);
            guiGraphics.drawString(mc.font, Component.literal(String.format("方位: %.1f°", worldAzimuth)), x, y + 12, color, false);
            String rangeStr = range > 0.0 ? FormatTool.format0D(Math.max(0, (int)range), "m") : "---m";
            guiGraphics.drawString(mc.font, Component.literal("距离: " + rangeStr), x, y + 24, color, false);
         }
      }
   }
}
