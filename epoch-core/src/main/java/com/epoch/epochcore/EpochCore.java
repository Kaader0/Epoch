package com.epoch.epochcore;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Epoch: one progression from the stone age to the space age, built on the mods in ../mods.
 * This mod holds the glue between them; its jar also carries every one of those mods (see build.gradle).
 */
@Mod(EpochCore.MODID)
public class EpochCore {
    public static final String MODID = "epochcore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EpochCore(IEventBus modBus) {
        EpochRegistry.register(modBus);
        com.epoch.epochcore.metal.EpochFluids.register(modBus);
        com.epoch.epochcore.geology.EpochOres.register(modBus);
        modBus.addListener(com.epoch.epochcore.tech.TechServer::registerPayloads);
    }
}
