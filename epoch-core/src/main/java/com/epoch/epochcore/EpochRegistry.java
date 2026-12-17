package com.epoch.epochcore;

import com.epoch.epochcore.rail.TankCarStationBlock;
import com.epoch.epochcore.rail.TankCarStationBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything Epoch Core adds to the game (blocks, items, block entities, sounds). */
public final class EpochRegistry {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EpochCore.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EpochCore.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EpochCore.MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, EpochCore.MODID);

    // Epoch menu sounds (files in assets/epochcore/sounds, listed in assets/epochcore/sounds.json)
    public static final DeferredHolder<SoundEvent, SoundEvent> GUI_HOVER = sound("gui_hover");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUI_CLICK = sound("gui_click");

    // Tank car loading station (Immersive Railroading tank cars <-> NTM pipes)
    public static final DeferredBlock<TankCarStationBlock> TANK_CAR_STATION = BLOCKS.register("tank_car_station",
            () -> new TankCarStationBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)));

    public static final DeferredItem<BlockItem> TANK_CAR_STATION_ITEM = ITEMS.registerSimpleBlockItem(TANK_CAR_STATION);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankCarStationBlockEntity>> TANK_CAR_STATION_BE =
            BLOCK_ENTITIES.register("tank_car_station",
                    () -> BlockEntityType.Builder.of(TankCarStationBlockEntity::new, TANK_CAR_STATION.get()).build(null));

    private EpochRegistry() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(EpochCore.MODID, name)));
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        SOUNDS.register(modBus);
        modBus.addListener(EpochRegistry::addToCreativeTabs);
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(TANK_CAR_STATION_ITEM.get());
        }
    }
}
