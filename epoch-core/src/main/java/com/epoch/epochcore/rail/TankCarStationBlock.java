package com.epoch.epochcore.rail;

import javax.annotation.Nullable;

import com.epoch.epochcore.EpochRegistry;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.items.machine.IItemFluidId;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Tank car loading station. Place it next to (or under) the track and connect NTM pipes to it.
 *
 *  - Right click: shows mode, fluid and buffer fill.
 *  - Sneak + right click (empty hand): switches between loading and unloading.
 *  - Right click with a fluid identifier: sets the fluid (only while the buffer is empty).
 *    An empty station also takes the fluid of the tank car parked at it.
 */
public class TankCarStationBlock extends Block implements EntityBlock {

    /** false = loading (pipes -> car), true = unloading (car -> pipes). */
    public static final BooleanProperty UNLOADING = BooleanProperty.create("unloading");

    public TankCarStationBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(UNLOADING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UNLOADING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TankCarStationBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != EpochRegistry.TANK_CAR_STATION_BE.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> ((TankCarStationBlockEntity) be).serverTick();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof IItemFluidId identifier)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TankCarStationBlockEntity station) {
            FluidType fluid = identifier.getType(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            if (station.setFluid(fluid)) {
                player.displayClientMessage(station.status(), true);
            } else {
                player.displayClientMessage(Component.literal("Empty the station before changing its fluid."), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (player.isShiftKeyDown()) {
                level.setBlock(pos, state.cycle(UNLOADING), Block.UPDATE_ALL);
            }
            if (level.getBlockEntity(pos) instanceof TankCarStationBlockEntity station) {
                player.displayClientMessage(station.status(), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
