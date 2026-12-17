package com.epoch.epochcore.geology;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * A TFC-style ore block: drops one ore piece, like TFC's own ore (its loot table is the piece plus
 * survives_explosion). The drop is done here instead of in 133 loot table files.
 */
public class OreBlock extends Block {
    private final Supplier<? extends Item> drop;

    public OreBlock(Properties properties, Supplier<? extends Item> drop) {
        super(properties);
        this.drop = drop;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        Float radius = params.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
        if (radius != null && radius > 0 && params.getLevel().random.nextFloat() > 1F / radius) {
            return List.of();
        }
        return List.of(new ItemStack(drop.get()));
    }
}
