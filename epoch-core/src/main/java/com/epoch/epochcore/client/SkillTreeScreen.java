package com.epoch.epochcore.client;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Skill tree menu, opened by the light bulb in EpochScreen.
 * Two tabs: COUNTRY (Production / Military / Society) and PLAYER (Skills / Politics).
 *
 * All positions below are in pixels of the 480x270 PNGs, so if you redraw an image
 * you only have to update the numbers here.
 */
public class SkillTreeScreen extends Screen {

    // Size of both PNGs.
    private static final int IMG_W = 480;
    private static final int IMG_H = 270;

    // A rectangle inside the PNG.
    private record Box(int x, int y, int w, int h) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    // Tabs at the top left.
    private static final Box COUNTRY_TAB = new Box(6, 4, 77, 32);
    private static final Box PLAYER_TAB = new Box(87, 4, 70, 32);

    // The three button slots on the left (the PLAYER tab uses the first two).
    private static final Box SLOT_1 = new Box(8, 49, 144, 39);
    private static final Box SLOT_2 = new Box(8, 97, 144, 39);
    private static final Box SLOT_3 = new Box(8, 146, 144, 39);

    // Where the two info values are written (just after "ERA:"/"TIER:" and "INTEL:").
    private static final Box INFO_LINE_1 = new Box(54, 218, 88, 10);
    private static final Box INFO_LINE_2 = new Box(62, 232, 80, 10);

    // The big dark area on the right, where the tree itself will go.
    private static final Box CONTENT = new Box(161, 7, 312, 256);

    /** A button on the left that picks which tree is shown on the right. */
    private enum Category {
        PRODUCTION("Production", SLOT_1),
        MILITARY("Military", SLOT_2),
        SOCIETY("Society", SLOT_3),
        SKILLS("Skills", SLOT_1),
        POLITICS("Politics", SLOT_2);

        final String label;
        final Box box;

        Category(String label, Box box) {
            this.label = label;
            this.box = box;
        }
    }

    private enum Tab {
        COUNTRY("skill_tree_country", "Era", Category.PRODUCTION, Category.MILITARY, Category.SOCIETY),
        PLAYER("skill_tree_player", "Tier", Category.SKILLS, Category.POLITICS);

        final ResourceLocation texture;
        final String firstInfoLabel;
        final Category[] categories;

        Tab(String textureName, String firstInfoLabel, Category... categories) {
            this.texture = ResourceLocation.fromNamespaceAndPath(
                    "epochcore", "textures/gui/" + textureName + ".png");
            this.firstInfoLabel = firstInfoLabel;
            this.categories = categories;
        }
    }

    private final Screen parent;

    // The button the mouse was on last frame, so the hover sound plays once per button.
    private Object lastHovered;

    private Tab tab = Tab.COUNTRY;
    private Category selected = Category.PRODUCTION;

    // Where the image is drawn on screen; recalculated on every resize.
    private int left;
    private int top;
    private double scaleX;
    private double scaleY;

    public SkillTreeScreen(Screen parent) {
        super(Component.literal("Skill Tree"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // Stretch the 480x270 image over the whole window. this.width / this.height are in
        // GUI-scaled pixels, so this adapts to any window size and GUI Scale.
        // On a 16:9 screen there is no stretching at all.
        left = 0;
        top = 0;
        scaleX = this.width / (double) IMG_W;
        scaleY = this.height / (double) IMG_H;
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        RenderSystem.enableBlend();
        graphics.blit(
                tab.texture,
                left, top, this.width, this.height, // where and how big on screen
                0, 0, IMG_W, IMG_H,                // the whole PNG
                IMG_W, IMG_H);
        RenderSystem.disableBlend();

        double imgX = toImgX(mouseX);
        double imgY = toImgY(mouseY);

        // Hover sound when the mouse moves onto a button (the closed tab or a category).
        Object hovered = hoveredButton(imgX, imgY);
        if (hovered != null && hovered != lastHovered) {
            EpochSounds.hover();
        }
        lastHovered = hovered;

        // Tabs: darken the one that is not open, highlight the one under the mouse.
        Box inactiveTab = tab == Tab.COUNTRY ? PLAYER_TAB : COUNTRY_TAB;
        fill(graphics, inactiveTab, 0x70000000);
        if (inactiveTab.contains(imgX, imgY)) {
            fill(graphics, inactiveTab, 0x25FFFFFF);
        }

        // Category buttons: white border on the selected one, light overlay on hover.
        for (Category c : tab.categories) {
            if (c == selected) {
                outline(graphics, c.box, 0xFFFFFFFF);
            }
            if (c.box.contains(imgX, imgY)) {
                fill(graphics, c.box, 0x30FFFFFF);
            }
        }

        // Info lines at the bottom left (placeholder values for now).
        drawInfo(graphics, INFO_LINE_1, tab == Tab.COUNTRY ? getEra() : getTier());
        // Country shows how much intel it makes per second, Player shows the intel they have.
        drawInfo(graphics, INFO_LINE_2, tab == Tab.COUNTRY ? getIntelPerSecond() + " / s" : String.valueOf(getIntel()));

        renderContent(graphics, mouseX, mouseY);
    }

    /** The right side. This is where the actual skill nodes will be drawn. */
    private void renderContent(GuiGraphics graphics, int mouseX, int mouseY) {
        int cx = sx(CONTENT.x);
        int cy = sy(CONTENT.y);
        int cw = sx(CONTENT.x + CONTENT.w) - cx;

        // Keep anything drawn here inside the dark area.
        graphics.enableScissor(cx, cy, cx + cw, sy(CONTENT.y + CONTENT.h));

        String title = (tab == Tab.COUNTRY ? "Country" : "Player") + " - " + selected.label;
        graphics.drawCenteredString(this.font, title, cx + cw / 2, cy + 8, 0xFFE8C66A);
        graphics.drawCenteredString(this.font, "Tree coming soon", cx + cw / 2, cy + 24, 0xFF9A8F80);

        graphics.disableScissor();
    }

    private void drawInfo(GuiGraphics graphics, Box box, String value) {
        // Scale the font so it fits the slot in the image (Minecraft's font is 8px high),
        // and center it vertically in the slot.
        float textScale = (float) (box.h * scaleY / 9.0);
        float textY = sy(box.y) + (float) (box.h * scaleY - 8 * textScale) / 2f;
        graphics.pose().pushPose();
        graphics.pose().translate(sx(box.x), textY, 0);
        graphics.pose().scale(textScale, textScale, 1);
        graphics.drawString(this.font, value, 0, 0, 0xFFFFFFFF, false);
        graphics.pose().popPose();
    }

    // ---------------------------------------------------------------- clicks

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double imgX = toImgX(mouseX);
            double imgY = toImgY(mouseY);

            if (COUNTRY_TAB.contains(imgX, imgY) && tab != Tab.COUNTRY) {
                EpochSounds.click();
                switchTab(Tab.COUNTRY);
                return true;
            }
            if (PLAYER_TAB.contains(imgX, imgY) && tab != Tab.PLAYER) {
                EpochSounds.click();
                switchTab(Tab.PLAYER);
                return true;
            }
            for (Category c : tab.categories) {
                if (c.box.contains(imgX, imgY)) {
                    EpochSounds.click();
                    selected = c;
                    System.out.println("EPOCH: " + c.label + " tree opened");
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The clickable thing under the mouse: the closed tab or a category button, or null. */
    private Object hoveredButton(double imgX, double imgY) {
        Box inactiveTab = tab == Tab.COUNTRY ? PLAYER_TAB : COUNTRY_TAB;
        if (inactiveTab.contains(imgX, imgY)) {
            return inactiveTab;
        }
        for (Category c : tab.categories) {
            if (c.box.contains(imgX, imgY)) {
                return c;
            }
        }
        return null;
    }

    private void switchTab(Tab newTab) {
        tab = newTab;
        selected = newTab.categories[0];
    }

    // ---------------------------------------------------------------- data (placeholders)

    // TODO: read these from the player / country data once it exists.
    private String getEra() {
        return "Stone Age";
    }

    // Players start at tier 0.
    private String getTier() {
        return "0";
    }

    // Intel the player has.
    private int getIntel() {
        return 0;
    }

    // Intel the country produces each second.
    private int getIntelPerSecond() {
        return 0;
    }

    // ---------------------------------------------------------------- helpers

    // Image pixel -> screen pixel.
    private int sx(int imgX) {
        return left + (int) Math.round(imgX * scaleX);
    }

    private int sy(int imgY) {
        return top + (int) Math.round(imgY * scaleY);
    }

    // Screen pixel -> image pixel.
    private double toImgX(double screenX) {
        return (screenX - left) / scaleX;
    }

    private double toImgY(double screenY) {
        return (screenY - top) / scaleY;
    }

    private void fill(GuiGraphics graphics, Box b, int color) {
        graphics.fill(sx(b.x), sy(b.y), sx(b.x + b.w), sy(b.y + b.h), color);
    }

    private void outline(GuiGraphics graphics, Box b, int color) {
        int x0 = sx(b.x), y0 = sy(b.y), x1 = sx(b.x + b.w), y1 = sy(b.y + b.h);
        graphics.renderOutline(x0, y0, x1 - x0, y1 - y0, color);
    }

    // ---------------------------------------------------------------- screen behaviour

    /** Escape goes back to the Epoch menu instead of closing everything. */
    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
