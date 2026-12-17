package cam72cam.immersiverailroading.epoch;

import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.gui.GuiUtil;
import com.hbm.inventory.gui.Production2Gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * EPOCH: the tank car's screen. A copy of NTM's GUIMachineFluidTank: same texture
 * (hbm:textures/gui/storage/gui_tank.png), same fluid column, tooltip and mode button,
 * drawn with NTM's own helpers.
 */
public class NtmTankCarScreen extends AbstractContainerScreen<NtmTankCarMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("hbm", "textures/gui/storage/gui_tank.png");

    // Same geometry as GUIMachineFluidTank.
    private static final int BAR_X = 71, BAR_TOP = 17, BAR_W = 34, BAR_H = 52, BAR_BOTTOM = 69;
    private static final int BTN_X = 151, BTN_Y = 34, BTN_W = 18, BTN_H = 18;

    public NtmTankCarScreen(NtmTankCarMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        FluidTankNTM tank = this.menu.getTank();
        if (tank != null && in17(BAR_X, BAR_TOP, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderComponentTooltip(this.font, GuiUtil.tankTooltip(tank), mouseX, mouseY);
        } else {
            this.renderTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        FluidTankNTM tank = this.menu.getTank();
        if (tank == null) {
            return;
        }
        int mode = this.menu.getMode();
        graphics.blit(TEXTURE, this.leftPos + BTN_X, this.topPos + BTN_Y, 176.0F, (float) (mode * 18), BTN_W, BTN_H, 256, 256);
        Production2Gui.drawTank(graphics, tank, this.leftPos + BAR_X, this.topPos + BAR_BOTTOM, BAR_W, BAR_H);
    }

    /** Centred title at y 6 and "Inventory" at the bottom, like the NTM tank. */
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title) / 2, 6, 4210752, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 4210752, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (in17(BTN_X, BTN_Y + 1, BTN_W, BTN_H, mouseX, mouseY)) {
            GuiUtil.playClickSound();
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** NTM's hit test: x <= mouse < x + w, y < mouse <= y + h (GUI relative). */
    private boolean in17(int x, int y, int w, int h, double mouseX, double mouseY) {
        double mx = mouseX - this.leftPos;
        double my = mouseY - this.topPos;
        return x <= mx && x + w > mx && y < my && y + h >= my;
    }
}
