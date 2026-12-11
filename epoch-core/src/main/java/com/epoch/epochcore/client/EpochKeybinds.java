
package com.epoch.epochcore.client;

import com.epoch.epochcore.EpochCore;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(
        modid = EpochCore.MODID,
        value = Dist.CLIENT
)
public class EpochKeybinds {

    public static final KeyMapping OPEN_EPOCH_MENU =
            new KeyMapping(
                    "key.epochcore.open_menu",
                    GLFW.GLFW_KEY_GRAVE_ACCENT,
                    "key.categories.epochcore"
            );

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_EPOCH_MENU);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (OPEN_EPOCH_MENU.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.screen == null) {
                minecraft.setScreen(new EpochScreen());
            } else if (minecraft.screen instanceof EpochScreen) {
                minecraft.setScreen(null);
            }
        }
    }
}
