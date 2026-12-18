package com.epoch.epochcore.client;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class EpochScreen extends Screen {

    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath("epochcore", "textures/gui/gui_main.png");

    // Size of the whole PNG file.
    private static final int TEXTURE_SIZE = 1024;

    // Where the panel actually sits inside the PNG (the rest is transparent).
    // If you redraw the image, update these four numbers.
    private static final int PANEL_U = 312;
    private static final int PANEL_V = 160;
    private static final int PANEL_W = 196;
    private static final int PANEL_H = 712;

    // Space between the panel and the screen edges, in GUI pixels.
    private static final int MARGIN = 10;

    // Panel height as a share of the screen height, and the gap to the left edge (GUI pixels).
    private static final float HEIGHT_SHARE = 0.4F;
    private static final int LEFT_MARGIN = 3;

    // Background behind the menu: no blur, only a light dark tint (ARGB, the first two digits are the
    // strength: 00 = none, FF = black). Minecraft's default menus use about C0.
    private static final int BACKGROUND_TINT = 0x50101010;

    /**
     * The 4 invisible buttons. y and height are in PNG pixels, measured from the top
     * of the panel (PANEL_V). Each button covers the full panel width.
     */
    private enum MenuButton {
        SKILL_TREE("Skill Tree", 0, 178),
        CIVILIZATION("Civilization", 178, 172),
        TRADING("Trading", 350, 172),
        ENCYCLOPEDIA("Encyclopedia", 522, 190);

        final String label;
        final int y;
        final int height;

        MenuButton(String label, int y, int height) {
            this.label = label;
            this.y = y;
            this.height = height;
        }
    }

    // Panel position and size on screen, recalculated whenever the window is resized.
    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private double scale;

    // The button the mouse was on last frame, so the hover sound plays once per button.
    private MenuButton lastHovered;

    // Opening animation: slides in from the left edge while growing to full size.
    private static final long OPEN_ANIM_MS = 180;
    private static final float OPEN_START_SCALE = 0.5F;
    // Set once, so coming back from the skill tree (or resizing) does not replay it.
    private final long openedAt = Util.getMillis();

    public EpochScreen() {
        super(Component.literal("Epoch Civilization Menu"));
    }

    @Override
    protected void init() {
        // this.width / this.height are already in GUI-scaled pixels, so this adapts to any
        // window size and any "GUI Scale" setting. init() runs again on every resize.
        // HEIGHT_SHARE of the screen height, stuck to the left.
        panelHeight = Math.max(40, Math.round((this.height - MARGIN * 2) * HEIGHT_SHARE));
        scale = (double) panelHeight / PANEL_H;
        panelWidth = (int) Math.round(PANEL_W * scale);

        left = LEFT_MARGIN;                  // stuck to the left side
        top = (this.height - panelHeight) / 2;   // centered vertically
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Darken the world behind the menu.
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        float progress = openProgress();
        boolean opening = progress < 1.0F;

        graphics.pose().pushPose();
        if (opening) {
            // Grow from the panel's left-middle point, starting just off the left edge of the screen.
            float scaleNow = OPEN_START_SCALE + (1.0F - OPEN_START_SCALE) * progress;
            float slideX = -(left + panelWidth) * (1.0F - progress);
            float centerY = top + panelHeight / 2.0F;
            graphics.pose().translate(left + slideX, centerY, 0);
            graphics.pose().scale(scaleNow, scaleNow, 1.0F);
            graphics.pose().translate(-left, -centerY, 0);
        }

        // Draw only the panel part of the PNG, stretched to panelWidth x panelHeight.
        RenderSystem.enableBlend();
        graphics.blit(
                BACKGROUND,
                left, top, panelWidth, panelHeight, // where and how big on screen
                PANEL_U, PANEL_V, PANEL_W, PANEL_H, // which part of the PNG
                TEXTURE_SIZE, TEXTURE_SIZE
        );
        RenderSystem.disableBlend();
        graphics.pose().popPose();

        // No hover or clicks until the panel has arrived.
        if (opening) {
            lastHovered = null;
            return;
        }

        // Light highlight + tooltip on the button under the mouse, so players see it is clickable.
        MenuButton hovered = buttonAt(mouseX, mouseY);
        if (hovered != null && hovered != lastHovered) {
            EpochSounds.hover();
        }
        lastHovered = hovered;
        if (hovered != null) {
            int y0 = top + (int) Math.round(hovered.y * scale);
            int y1 = top + (int) Math.round((hovered.y + hovered.height) * scale);
            graphics.fill(left, y0, left + panelWidth, y1, 0x30FFFFFF);
            graphics.renderTooltip(this.font, Component.literal(hovered.label), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && openProgress() >= 1.0F) {
            MenuButton clicked = buttonAt(mouseX, mouseY);
            if (clicked != null) {
                EpochSounds.click();
                onButtonClicked(clicked);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** 0 -> 1 over OPEN_ANIM_MS, eased out (fast start, soft landing). */
    private float openProgress() {
        float t = Math.min(1.0F, (Util.getMillis() - openedAt) / (float) OPEN_ANIM_MS);
        float inverse = 1.0F - t;
        return 1.0F - inverse * inverse * inverse;
    }

    /** Put what each button does here. */
    private void onButtonClicked(MenuButton button) {
        switch (button) {
            case SKILL_TREE -> this.minecraft.setScreen(new SkillTreeScreen(this));
            case CIVILIZATION -> System.out.println("EPOCH: Civilization clicked!");
            case TRADING -> System.out.println("EPOCH: Trading clicked!");
            case ENCYCLOPEDIA -> System.out.println("EPOCH: Encyclopedia clicked!");
        }
    }

    /** Which button is under the mouse, or null. */
    private MenuButton buttonAt(double mouseX, double mouseY) {
        if (mouseX < left || mouseX >= left + panelWidth) {
            return null;
        }
        // Convert the screen position back to PNG pixels inside the panel.
        double panelY = (mouseY - top) / scale;
        for (MenuButton b : MenuButton.values()) {
            if (panelY >= b.y && panelY < b.y + b.height) {
                return b;
            }
        }
        return null;
    }

    /** Replaces Minecraft's blurred, dark menu background with a light tint, so the world stays sharp. */
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, BACKGROUND_TINT);
    }

    /** The menu key closes every Epoch menu (Minecraft does not pass keybinds on while a screen is open). */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (EpochKeybinds.OPEN_EPOCH_MENU.matches(keyCode, scanCode)) {
            this.minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
