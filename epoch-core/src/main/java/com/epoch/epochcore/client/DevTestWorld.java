package com.epoch.epochcore.client;

import com.epoch.epochcore.EpochCore;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Dev only: with {@code -Depoch.testWorld=<name>} (set by the "Epoch Client" run), the game skips the menus and
 * opens that world as soon as the title screen appears. The first time, it creates it: creative, cheats on.
 * Delete {@code epoch-core/run/saves/<name>} for a fresh world. Players never set the property, so this is inert.
 */
@EventBusSubscriber(modid = EpochCore.MODID, value = Dist.CLIENT)
public final class DevTestWorld {
    private static final String NAME = System.getProperty("epoch.testWorld", "");
    private static boolean opened;
    private static boolean creating;

    private DevTestWorld() {}

    @SubscribeEvent
    static void onScreenInit(ScreenEvent.Init.Post event) {
        if (NAME.isBlank()) return;
        Minecraft mc = Minecraft.getInstance();

        if (!opened && event.getScreen() instanceof TitleScreen title) {
            opened = true;
            if (mc.getLevelSource().levelExists(NAME)) {
                mc.createWorldOpenFlows().openWorld(NAME, () -> mc.setScreen(title));
            } else {
                creating = true;
                CreateWorldScreen.openFresh(mc, title);
            }
        } else if (creating && event.getScreen() instanceof CreateWorldScreen screen) {
            creating = false;
            WorldCreationUiState ui = screen.getUiState();
            ui.setName(NAME);
            ui.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
            ui.setAllowCommands(true);
            try {
                // Same as pressing "Create New World".
                Method create = CreateWorldScreen.class.getDeclaredMethod("onCreate");
                create.setAccessible(true);
                create.invoke(screen);
            } catch (ReflectiveOperationException e) {
                EpochCore.LOGGER.warn("Could not create the test world; create '{}' by hand once", NAME, e);
            }
        }
    }
}
