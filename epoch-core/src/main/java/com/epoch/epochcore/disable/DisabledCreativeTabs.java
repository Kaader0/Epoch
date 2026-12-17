package com.epoch.epochcore.disable;

import java.util.ArrayList;
import java.util.List;

import com.epoch.epochcore.EpochCore;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/** Removes everything in {@link DisabledContent#IDS} from every creative tab and from creative search. */
@EventBusSubscriber(modid = EpochCore.MODID)
public final class DisabledCreativeTabs {

    private DisabledCreativeTabs() {
    }

    // LOWEST so it runs after other mods have added their items.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBuildTab(BuildCreativeModeTabContentsEvent event) {
        List<ItemStack> toRemove = new ArrayList<>();
        for (ItemStack stack : event.getParentEntries()) {
            if (DisabledContent.isDisabled(stack)) {
                toRemove.add(stack);
            }
        }
        for (ItemStack stack : event.getSearchEntries()) {
            if (DisabledContent.isDisabled(stack)) {
                toRemove.add(stack);
            }
        }
        for (ItemStack stack : toRemove) {
            event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
}
