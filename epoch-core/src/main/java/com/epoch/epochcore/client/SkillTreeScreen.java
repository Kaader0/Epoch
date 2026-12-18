package com.epoch.epochcore.client;

import com.epoch.epochcore.tech.Tech;
import com.epoch.epochcore.tech.TechSync;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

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

    /** The right side: the tech nodes of the selected category, from techs.json. */
    private void renderContent(GuiGraphics graphics, int mouseX, int mouseY) {
        int cx = sx(CONTENT.x);
        int cy = sy(CONTENT.y);
        int cw = sx(CONTENT.x + CONTENT.w) - cx;

        // Keep anything drawn here inside the dark area.
        graphics.enableScissor(cx, cy, cx + cw, sy(CONTENT.y + CONTENT.h));

        String title = (tab == Tab.COUNTRY ? "Country" : "Player") + " - " + selected.label;
        graphics.drawCenteredString(this.font, title, cx + cw / 2, cy + 8, 0xFFE8C66A);

        TechSync s = TechSync.client;
        if (tab == Tab.COUNTRY && s.nation().isEmpty()) {
            graphics.drawCenteredString(this.font, "You are not in a nation.", cx + cw / 2, cy + 30, 0xFF9A8F80);
            graphics.drawCenteredString(this.font, "/nation create <name> or /nation join <name>", cx + cw / 2, cy + 42, 0xFF9A8F80);
            graphics.disableScissor();
            return;
        }
        if (tab == Tab.COUNTRY) {
            graphics.drawCenteredString(this.font, s.nation(), cx + cw / 2, cy + 20, 0xFFFFFFFF);
        }

        Map<Tech, Box> nodes = layout();
        Tech hovered = null;

        // Lines first, from each prerequisite in this category to the tech that needs it.
        for (var e : nodes.entrySet()) {
            for (String req : e.getKey().requires()) {
                Box from = nodes.get(Tech.ALL.get(req));
                if (from == null) continue;
                Box to = e.getValue();
                int x0 = sx(from.x + from.w), y0 = sy(from.y + NODE_ICON / 2), x1 = sx(to.x), y1 = sy(to.y + NODE_ICON / 2);
                int mid = (x0 + x1) / 2;
                int color = has(req) ? 0xFFE8C66A : 0xFF5A5040;
                graphics.fill(x0, y0, mid + 1, y0 + 1, color);
                graphics.fill(mid, Math.min(y0, y1), mid + 1, Math.max(y0, y1) + 1, color);
                graphics.fill(mid, y1, x1, y1 + 1, color);
            }
        }

        for (var e : nodes.entrySet()) {
            Tech t = e.getKey();
            Box b = e.getValue();
            Box icon = new Box(b.x, b.y, NODE_ICON, NODE_ICON);
            Box banner = new Box(b.x + NODE_ICON, b.y + 4, b.w - NODE_ICON, NODE_ICON - 8);
            boolean done = has(t.id());
            boolean researching = t.id().equals(s.researching());
            boolean open = t.requires().stream().allMatch(this::has);
            int border = done ? 0xFFE8C66A : researching ? 0xFF6AB0E8 : open ? 0xFFFFFFFF : 0xFF5A5040;

            // ponytail: plain boxes until we have the circle + banner node frame as a PNG.
            fill(graphics, banner, 0xFF1A1C24);
            outline(graphics, banner, border);
            fill(graphics, icon, 0xFF1A1C24);
            outline(graphics, icon, border);

            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(t.icon()));
            graphics.renderItem(new ItemStack(item == Items.AIR ? Items.PAPER : item),
                    (sx(icon.x) + sx(icon.x + icon.w)) / 2 - 8, (sy(icon.y) + sy(icon.y + icon.h)) / 2 - 8);

            // Name, shrunk to fit the banner.
            int bw = sx(banner.x + banner.w) - sx(banner.x) - 6;
            float textScale = Math.min(1f, bw / (float) Math.max(1, this.font.width(t.name())));
            graphics.pose().pushPose();
            graphics.pose().translate(sx(banner.x) + 4, (sy(banner.y) + sy(banner.y + banner.h)) / 2f - 4 * textScale, 200);
            graphics.pose().scale(textScale, textScale, 1);
            graphics.drawString(this.font, t.name(), 0, 0, done ? 0xFFE8C66A : open ? 0xFFFFFFFF : 0xFF8A8070, false);
            graphics.pose().popPose();

            if (researching) {
                int x0 = sx(banner.x), x1 = sx(banner.x + banner.w), y = sy(banner.y + banner.h) + 1;
                graphics.fill(x0, y, x1, y + 2, 0xFF303030);
                graphics.fill(x0, y, x0 + (int) ((x1 - x0) * Math.min(1, s.progress() / t.cost())), y + 2, 0xFF6AB0E8);
            }
            if (b.contains(toImgX(mouseX), toImgY(mouseY))) hovered = t;
        }

        graphics.disableScissor();
        if (hovered != null) graphics.renderComponentTooltip(this.font, tooltip(hovered), mouseX, mouseY);
    }

    // Node size in image pixels: a square icon, then the name banner. Columns follow the prerequisites.
    private static final int NODE_ICON = 22;
    private static final int NODE_W = 96;
    private static final int COL_W = 102;
    private static final int ROW_H = 32;

    /** Where each tech of the selected category goes: one column per step of prerequisites. */
    private Map<Tech, Box> layout() {
        String tree = tab == Tab.COUNTRY ? "country" : "player";
        String category = selected.name().toLowerCase();
        Map<Tech, Box> nodes = new LinkedHashMap<>();
        Map<Integer, Integer> rows = new HashMap<>();
        for (Tech t : Tech.ALL.values()) {
            if (!t.tree().equals(tree) || !t.category().equals(category)) continue;
            int col = depth(t, category);
            int row = rows.merge(col, 1, Integer::sum) - 1;
            nodes.put(t, new Box(CONTENT.x + 6 + col * COL_W, CONTENT.y + 34 + row * ROW_H, NODE_W, NODE_ICON));
        }
        return nodes;
    }

    private static int depth(Tech t, String category) {
        int d = 0;
        for (String req : t.requires()) {
            Tech r = Tech.ALL.get(req);
            if (r != null && r.category().equals(category) && r.tree().equals(t.tree())) d = Math.max(d, depth(r, category) + 1);
        }
        return d;
    }

    /** Whether this client's player (or their nation, for country techs) has the tech. */
    private boolean has(String id) {
        Tech t = Tech.ALL.get(id);
        if (t == null) return false;
        return t.isCountry() ? TechSync.client.nationTechs().contains(id) : TechSync.client.techs().contains(id);
    }

    private List<Component> tooltip(Tech t) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(t.name()).withStyle(ChatFormatting.GOLD));
        if (!t.description().isEmpty()) lines.add(Component.literal(t.description()).withStyle(ChatFormatting.GRAY));
        lines.add(Component.literal((t.isCountry() ? "Research cost: " : "Costs intelligence: ") + (int) t.cost()));
        for (String req : t.requires()) {
            Tech r = Tech.ALL.get(req);
            if (r == null) continue;
            lines.add(Component.literal((has(req) ? "✔ " : "✘ ") + r.name() + (r.isCountry() ? " (country)" : " (player)"))
                    .withStyle(has(req) ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        TechSync s = TechSync.client;
        if (has(t.id())) {
            lines.add(Component.literal(t.isCountry() ? "Researched" : "Learned").withStyle(ChatFormatting.GREEN));
        } else if (t.id().equals(s.researching())) {
            double left = s.rate() > 0 ? (t.cost() - s.progress()) / s.rate() : Double.POSITIVE_INFINITY;
            lines.add(Component.literal("Researching: " + (int) s.progress() + " / " + (int) t.cost()
                    + (Double.isInfinite(left) ? " (no intelligence)" : ", " + (long) Math.ceil(left) + " s left"))
                    .withStyle(ChatFormatting.AQUA));
        } else {
            lines.add(Component.literal(t.isCountry() ? "Click to research" : "Click to learn").withStyle(ChatFormatting.YELLOW));
        }
        return lines;
    }

    /** The tech node under the mouse, or null. */
    private Tech nodeAt(double imgX, double imgY) {
        if (tab == Tab.COUNTRY && TechSync.client.nation().isEmpty()) return null;
        for (var e : layout().entrySet()) {
            if (e.getValue().contains(imgX, imgY)) return e.getKey();
        }
        return null;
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
            Tech node = nodeAt(imgX, imgY);
            if (node != null && !has(node.id())) {
                EpochSounds.click();
                PacketDistributor.sendToServer(new TechSync.Start(node.id()));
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
        return nodeAt(imgX, imgY);
    }

    private void switchTab(Tab newTab) {
        tab = newTab;
        selected = newTab.categories[0];
    }

    // ---------------------------------------------------------------- data

    // TODO: eras and tiers once they exist.
    private String getEra() {
        return "Stone Age";
    }

    // Players start at tier 0.
    private String getTier() {
        return "0";
    }

    // Intel the player has.
    private long getIntel() {
        return (long) TechSync.client.intel();
    }

    // Intel the country produces each second: sum of its members' intel / 5000.
    private String getIntelPerSecond() {
        return String.format("%.2f", TechSync.client.rate());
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
