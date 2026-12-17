package com.epoch.epochcore.metal;

import com.epoch.epochcore.EpochCore;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Draws Epoch's molten metals with TFC's molten texture, tinted with each metal's colour. */
@EventBusSubscriber(modid = EpochCore.MODID, value = Dist.CLIENT)
public final class EpochFluidsClient {

    // The texture TFC uses for all its molten metals (ClientEventHandler.MOLTEN_STILL / MOLTEN_FLOW).
    private static final ResourceLocation MOLTEN_STILL = ResourceLocation.fromNamespaceAndPath("tfc", "block/molten_still");
    private static final ResourceLocation MOLTEN_FLOW = ResourceLocation.fromNamespaceAndPath("tfc", "block/molten_flow");

    private EpochFluidsClient() {
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        for (EpochFluids.Molten molten : EpochFluids.ALL) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return MOLTEN_STILL;
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return MOLTEN_FLOW;
                }

                @Override
                public int getTintColor() {
                    return molten.color;
                }
            }, molten.type.get());
        }
    }
}
