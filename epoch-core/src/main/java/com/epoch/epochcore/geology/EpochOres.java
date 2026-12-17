package com.epoch.epochcore.geology;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.epoch.epochcore.EpochCore;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Epoch's TFC ores, named like TFC's own:
 *   block epochcore:ore/<poor|normal|rich>_<mineral>/<rock>  (in the vein, one per host rock, with a block item like TFC's)
 *   block epochcore:ore/small_<mineral>                      (surface indicator)
 *   item  epochcore:ore/<small|poor|normal|rich>_<mineral>   (what they drop)
 *   items epochcore:rocky_chunks_/chunks_/dirty_dust_/dirty_pile_<mineral> for the minerals TFC Ore Washing has no items for.
 */
public final class EpochOres {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EpochCore.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EpochCore.MODID);

    public static final Map<Mineral, Map<Mineral.Grade, DeferredItem<Item>>> PIECES = new EnumMap<>(Mineral.class);
    public static final Map<Mineral, DeferredBlock<Block>> SMALL_ORES = new EnumMap<>(Mineral.class);
    public static final List<DeferredBlock<Block>> ORES = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> ORE_ITEMS = new ArrayList<>();
    public static final List<DeferredItem<Item>> WASHING = new ArrayList<>();

    static {
        for (Mineral mineral : Mineral.values()) {
            Map<Mineral.Grade, DeferredItem<Item>> pieces = new EnumMap<>(Mineral.Grade.class);
            for (Mineral.Grade grade : Mineral.Grade.values()) {
                pieces.put(grade, ITEMS.registerSimpleItem("ore/" + grade.id + "_" + mineral.id));
            }
            PIECES.put(mineral, pieces);

            for (Mineral.Grade grade : List.of(Mineral.Grade.POOR, Mineral.Grade.NORMAL, Mineral.Grade.RICH)) {
                DeferredItem<Item> drop = pieces.get(grade);
                for (Mineral.Rock rock : mineral.hosts) {
                    DeferredBlock<Block> ore = BLOCKS.<Block>registerBlock("ore/" + grade.id + "_" + mineral.id + "/" + rock.id,
                            p -> new OreBlock(p, drop),
                            Block.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE)
                                    .strength(rock.oreHardness, 10).requiresCorrectToolForDrops());
                    ORES.add(ore);
                    ORE_ITEMS.add(ITEMS.registerSimpleBlockItem(ore));
                }
            }

            DeferredItem<Item> small = pieces.get(Mineral.Grade.SMALL);
            SMALL_ORES.put(mineral, BLOCKS.<Block>registerBlock("ore/small_" + mineral.id,
                    p -> new SmallOreBlock(p, small),
                    Block.Properties.of().mapColor(MapColor.GRASS).strength(0.05F, 0.0F).sound(SoundType.NETHER_ORE)
                            .noCollission().noOcclusion().pushReaction(PushReaction.DESTROY)));

            if (!mineral.washedByOreWashing) {
                for (String stage : List.of("rocky_chunks_", "chunks_", "dirty_dust_", "dirty_pile_")) {
                    WASHING.add(ITEMS.registerSimpleItem(stage + mineral.id));
                }
            }
        }

        // Pellets and briquets for the NTM powders TFC Ore Washing has none for (it has galena, bauxite, uraninite):
        // 4 powders -> pellet, 4 pellets -> briquet, melted in TFC (data from src/geology/gen_geology.py)
        for (String metal : List.of("titanium", "tungsten", "beryllium")) {
            WASHING.add(ITEMS.registerSimpleItem("pellet_" + metal));
            WASHING.add(ITEMS.registerSimpleItem("briquet_" + metal));
        }
    }

    private EpochOres() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(EpochOres::addToTabs);
    }

    private static void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            PIECES.values().forEach(grades -> grades.values().forEach(event::accept));
            WASHING.forEach(event::accept);
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            ORE_ITEMS.forEach(event::accept);
        }
    }
}
