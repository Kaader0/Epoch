package cam72cam.immersiverailroading.epoch;

import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.gui.GuiUtil;
import com.hbm.inventory.gui.Production2Gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * EPOCH: locomotive fuel screen (textures/gui/epoch/locomotive_diesel.png and locomotive_steam.png).
 * The fluid is drawn with NTM's own tank renderer and tooltip.
 */
public class LocoFuelScreen extends AbstractContainerScreen<LocoFuelMenu> {

    private static final ResourceLocation DIESEL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("immersiverailroading", "textures/gui/epoch/locomotive_diesel.png");
    private static final ResourceLocation STEAM_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("immersiverailroading", "textures/gui/epoch/locomotive_steam.png");

    // Tank interior, same place in both textures.
    private static final int TANK_X = 71, TANK_TOP = 17, TANK_W = 83, TANK_H = 52, TANK_BOTTOM = 69;

    /** The tank's level marks (x, y, width, height), redrawn over the fluid so they stay visible. */
    private static final int[][] TANK_MARKS = {
            {71, 17, 17, 1}, {71, 30, 17, 1}, {71, 43, 17, 1}, {71, 56, 17, 1},
            {148, 17, 6, 1}, {148, 21, 6, 1}, {148, 25, 6, 1}, {148, 29, 6, 1}, {148, 33, 6, 1},
            {148, 37, 6, 1}, {148, 41, 6, 1}, {148, 45, 6, 1}, {148, 49, 6, 1}, {148, 53, 6, 1},
            {148, 57, 6, 1}, {148, 61, 6, 1}, {148, 65, 6, 1},
            {152, 19, 2, 1}, {152, 23, 2, 1}, {152, 27, 2, 1}, {152, 31, 2, 1}, {152, 35, 2, 1},
            {152, 39, 2, 1}, {152, 43, 2, 1}, {152, 47, 2, 1}, {152, 51, 2, 1}, {152, 55, 2, 1},
            {152, 59, 2, 1}, {152, 63, 2, 1}, {152, 67, 2, 1},
    };

    // Steam: firebox slot frames (7, from x 26) and the flame icon (lit copy at 177,95 in the texture).
    private static final int FIREBOX_X = 26, FIREBOX_Y = 111, FIREBOX_STEP = 18;
    private static final int FLAME_X = 80, FLAME_Y = 93, FLAME_U = 177, FLAME_V = 95, FLAME_SIZE = 18;

    private final boolean steam;
    private final ResourceLocation texture;

    public LocoFuelScreen(LocoFuelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.steam = menu.getKind() == LocoFuelMenu.Kind.STEAM;
        this.texture = steam ? STEAM_TEXTURE : DIESEL_TEXTURE;
        this.imageWidth = steam ? 177 : 176;
        this.imageHeight = steam ? 253 : 199;
        this.titleLabelY = 5;
        this.inventoryLabelX = steam ? 9 : 8;
        this.inventoryLabelY = steam ? 159 : 105;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        FluidTankNTM tank = this.menu.getDisplayTank();
        double mx = mouseX - this.leftPos;
        double my = mouseY - this.topPos;
        if (tank != null && mx >= TANK_X && mx < TANK_X + TANK_W && my >= TANK_TOP && my < TANK_TOP + TANK_H) {
            graphics.renderComponentTooltip(this.font, GuiUtil.tankTooltip(tank), mouseX, mouseY);
        } else {
            this.renderTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        graphics.blit(texture, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);

        FluidTankNTM tank = this.menu.getDisplayTank();
        if (tank != null) {
            Production2Gui.drawTank(graphics, tank, leftPos + TANK_X, topPos + TANK_BOTTOM, TANK_W, TANK_H);
            for (int[] mark : TANK_MARKS) {
                graphics.blit(texture, leftPos + mark[0], topPos + mark[1], (float) mark[0], (float) mark[1], mark[2], mark[3], 256, 256);
            }
        }

        if (steam) {
            // Firebox frames this locomotive does not have are darkened.
            int slots = this.menu.getFireboxSlots();
            for (int i = slots; i < LocoFuelMenu.STEAM_FIREBOX_SLOTS; i++) {
                int x = leftPos + FIREBOX_X + i * FIREBOX_STEP;
                int y = topPos + FIREBOX_Y;
                graphics.fill(x, y, x + 18, y + 18, 0xB0000000);
            }
            if (this.menu.isBurning()) {
                graphics.blit(texture, leftPos + FLAME_X, topPos + FLAME_Y, (float) FLAME_U, (float) FLAME_V, FLAME_SIZE, FLAME_SIZE, 256, 256);
            }
        }
        RenderSystem.disableBlend();
    }

    /** Centred title in the top panel and "Inventory" above the player's slots. */
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title) / 2, this.titleLabelY, 4210752, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }
}
