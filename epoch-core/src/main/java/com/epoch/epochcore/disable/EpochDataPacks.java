package com.epoch.epochcore.disable;

import com.epoch.epochcore.EpochCore;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Registers Epoch's built-in data packs (folders under src/main/resources/packs/).
 *
 * They are always on and sit above every mod's own data, so a file in them replaces the file
 * with the same path from any mod, whatever order the mods load in. This is how Epoch changes
 * other mods' recipes, advancements and worldgen without editing the forks.
 *
 * packs/create_removals: switches off the Create features Epoch removes (see DisabledContent).
 * packs/epoch_geology: stops NTM generating the ores Epoch now places as TFC veins (geology/Mineral), and points
 * TFC Ore Washing's last washing step for galena, bauxite and uraninite at NTM's powders.
 * A file containing  "neoforge:conditions": [{"type": "neoforge:false"}]  is skipped by the game,
 * which is how a recipe, advancement or biome modifier is deleted from a data pack.
 */
@EventBusSubscriber(modid = EpochCore.MODID)
public final class EpochDataPacks {

    private EpochDataPacks() {
    }

    @SubscribeEvent
    public static void addPacks(AddPackFindersEvent event) {
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(EpochCore.MODID, "packs/create_removals"),
                PackType.SERVER_DATA,
                Component.literal("Epoch: Create removals"),
                PackSource.BUILT_IN,
                true,                // always active, cannot be turned off
                Pack.Position.TOP    // above every mod's data
        );
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(EpochCore.MODID, "packs/epoch_geology"),
                PackType.SERVER_DATA,
                Component.literal("Epoch: TFC geology"),
                PackSource.BUILT_IN,
                true,
                Pack.Position.TOP
        );
    }
}
