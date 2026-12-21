package com.epoch.epochcore.client;

import com.epoch.epochcore.EpochCore;
import com.epoch.epochcore.tech.TechSync;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** The player's intelligence, top left of the screen. */
@EventBusSubscriber(modid = EpochCore.MODID, value = Dist.CLIENT)
public final class IntelHud {

    private IntelHud() {}

    @SubscribeEvent
    static void register(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(EpochCore.MODID, "intel"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
            graphics.drawString(mc.font, "Intelligence: " + (long) TechSync.client.intel(), 4, 4, 0xFFE8C66A);
        });
    }
}
