package com.rhythm.dragon_vehicle_deployer.client.screen;

import com.rhythm.dragon_vehicle_deployer.menu.DeployerConfigMenu;
import com.rhythm.dragon_vehicle_deployer.network.DeployerSettingsPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
public class DeployerConfigScreen extends AbstractContainerScreen<DeployerConfigMenu> {
   private int localInterval = -1;
   private int localAutoSpawn = -1;
   private int localIdleTimeout = -1;

   public DeployerConfigScreen(DeployerConfigMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
      this.imageWidth = 250;
      this.imageHeight = 200;
   }

   private int getDisplayInterval() {
      return this.localInterval >= 0 ? this.localInterval : ((DeployerConfigMenu)this.menu).getSpawnIntervalSeconds();
   }

   private boolean getDisplayAutoSpawn() {
      return this.localAutoSpawn >= 0 ? this.localAutoSpawn == 1 : ((DeployerConfigMenu)this.menu).isAutoSpawnEnabled();
   }

   private int getDisplayIdleTimeout() {
      return this.localIdleTimeout >= 0 ? this.localIdleTimeout : ((DeployerConfigMenu)this.menu).getIdleClearTimeoutSeconds();
   }

   protected void init() {
      super.init();
      int cx = this.leftPos + this.imageWidth / 2;
      int btnW = 32;
      int btnH = 20;
      int gap = 6;
      int row1Y = this.topPos + 35;
      this.addRenderableWidget(
         Button.builder(Component.literal("-60"), b -> this.localInterval = Math.max(5, this.getDisplayInterval() - 60))
            .bounds(cx - 80 - btnW, row1Y, btnW, btnH)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("-5"), b -> this.localInterval = Math.max(5, this.getDisplayInterval() - 5))
            .bounds(cx - 80 + btnW + gap, row1Y, btnW, btnH)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("+5"), b -> this.localInterval = Math.min(3600, this.getDisplayInterval() + 5))
            .bounds(cx + 80 - btnW - btnW - gap, row1Y, btnW, btnH)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("+60"), b -> this.localInterval = Math.min(3600, this.getDisplayInterval() + 60))
            .bounds(cx + 80, row1Y, btnW, btnH)
            .build()
      );
      int row2Y = row1Y + 40;
      this.addRenderableWidget(
         Button.builder(Component.translatable("gui.dragonrise_reforge.toggle"), b -> this.localAutoSpawn = this.getDisplayAutoSpawn() ? 0 : 1)
            .bounds(cx - 40, row2Y, 80, btnH)
            .build()
      );
      int row3Y = row2Y + 40;
      this.addRenderableWidget(
         Button.builder(Component.literal("-60"), b -> this.localIdleTimeout = Math.max(0, this.getDisplayIdleTimeout() - 60))
            .bounds(cx - 80 - btnW, row3Y, btnW, btnH)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("-5"), b -> this.localIdleTimeout = Math.max(0, this.getDisplayIdleTimeout() - 5))
            .bounds(cx - 80 + btnW + gap, row3Y, btnW, btnH)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("+5"), b -> this.localIdleTimeout = Math.min(36000, this.getDisplayIdleTimeout() + 5))
            .bounds(cx + 80 - btnW - btnW - gap, row3Y, btnW, btnH)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("+60"), b -> this.localIdleTimeout = Math.min(36000, this.getDisplayIdleTimeout() + 60))
            .bounds(cx + 80, row3Y, btnW, btnH)
            .build()
      );
      int row4Y = row3Y + 30;
      this.addRenderableWidget(
         Button.builder(
               Component.translatable("gui.dragonrise_reforge.confirm"),
               b -> {
                  PacketDistributor.sendToServer(
                     new DeployerSettingsPacket(
                        ((DeployerConfigMenu)this.menu).getPos(), this.getDisplayInterval(), this.getDisplayAutoSpawn(), this.getDisplayIdleTimeout()
                     ),
                     new CustomPacketPayload[0]
                  );
                  this.onClose();
               }
            )
            .bounds(cx - 50, row4Y, 100, btnH)
            .build()
      );
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      graphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, -870178270);
      graphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + 1, -7829368);
      graphics.fill(this.leftPos, this.topPos + this.imageHeight - 1, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, -7829368);
      graphics.fill(this.leftPos, this.topPos, this.leftPos + 1, this.topPos + this.imageHeight, -7829368);
      graphics.fill(this.leftPos + this.imageWidth - 1, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, -7829368);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      super.render(graphics, mouseX, mouseY, partialTick);
      int cx = this.leftPos + this.imageWidth / 2;
      graphics.drawCenteredString(this.font, Component.translatable("container.dragonrise_reforge.deployer_config"), cx, this.topPos + 8, 16777215);
      int row1LabelY = this.topPos + 25;
      int row1Y = this.topPos + 35;
      graphics.drawString(this.font, Component.translatable("gui.dragonrise_reforge.spawn_interval"), this.leftPos + 8, row1LabelY, 11184810, false);
      graphics.drawCenteredString(this.font, this.getDisplayInterval() + "s", cx, row1Y + 6, 5635925);
      int row2LabelY = row1Y + 30;
      graphics.drawString(this.font, Component.translatable("gui.dragonrise_reforge.auto_spawn"), this.leftPos + 8, row2LabelY, 11184810, false);
      boolean autoOn = this.getDisplayAutoSpawn();
      String statusText = autoOn
         ? Component.translatable("gui.dragonrise_reforge.enabled").getString()
         : Component.translatable("gui.dragonrise_reforge.disabled").getString();
      int statusColor = autoOn ? 5635925 : 16733525;
      int statusX = this.leftPos + 8 + this.font.width(Component.translatable("gui.dragonrise_reforge.auto_spawn")) + 6;
      graphics.drawString(this.font, statusText, statusX, row2LabelY, statusColor, false);
      int row3LabelY = row2LabelY + 40;
      int row3BtnY = row3LabelY + 10;
      graphics.drawString(this.font, Component.translatable("gui.dragonrise_reforge.idle_clear_timeout"), this.leftPos + 8, row3LabelY, 11184810, false);
      int idleVal = this.getDisplayIdleTimeout();
      if (idleVal == 0) {
         graphics.drawCenteredString(this.font, Component.translatable("gui.dragonrise_reforge.disabled").getString(), cx, row3BtnY + 6, 16733525);
      } else {
         graphics.drawCenteredString(this.font, idleVal + "s", cx, row3BtnY + 6, 5635925);
      }

      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
   }
}
