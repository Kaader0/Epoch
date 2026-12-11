
package com.epoch.epochcore.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class EpochScreen extends Screen {

    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(
                    "epochcore",
                    "textures/gui/gui_main.png"
            );

    private static final int TEXTURE_SIZE = 1024;

    private int left;
    private int top;
    private int imageSize;

    private double scale;

    public EpochScreen() {
        super(Component.literal("Epoch Civilization Menu"));
    }

    @Override
    protected void init() {
        // Make the image large while keeping it on the left
        imageSize = Math.min(800, this.height - 40);

        left = 20;
        top = (this.height - imageSize) / 2;

        scale = imageSize / 1024.0;
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        // Darken the world behind the transparent image
        this.renderBackground(
                graphics,
                mouseX,
                mouseY,
                partialTick
        );

        // Draw the original image
        graphics.blit(
                BACKGROUND,
                left,
                top,
                0,
                0,
                imageSize,
                imageSize,
                TEXTURE_SIZE,
                TEXTURE_SIZE
        );
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        // BUTTON 1: LIGHT BULB
        if (inside(mouseX, mouseY, 315, 162, 190, 175)) {
            System.out.println("EPOCH: Technology clicked!");
            return true;
        }

        // BUTTON 2: TEMPLE
        if (inside(mouseX, mouseY, 315, 338, 190, 172)) {
            System.out.println("EPOCH: Civilization clicked!");
            return true;
        }

        // BUTTON 3: MARKET
        if (inside(mouseX, mouseY, 315, 512, 190, 169)) {
            System.out.println("EPOCH: Trading clicked!");
            return true;
        }

        // BUTTON 4: QUESTION MARK
        if (inside(mouseX, mouseY, 315, 686, 190, 182)) {
            System.out.println("EPOCH: Encyclopedia clicked!");
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean inside(
            double mouseX,
            double mouseY,
            int x,
            int y,
            int width,
            int height
    ) {
        double screenX = left + x * scale;
        double screenY = top + y * scale;

        double screenWidth = width * scale;
        double screenHeight = height * scale;

        return mouseX >= screenX
                && mouseX < screenX + screenWidth
                && mouseY >= screenY
                && mouseY < screenY + screenHeight;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
