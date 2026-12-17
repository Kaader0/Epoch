package com.epoch.epochcore.metal;

import java.util.ArrayList;
import java.util.List;

import com.epoch.epochcore.EpochCore;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Molten metals Epoch adds to TFC's metallurgy. They behave like TFC's own molten metals
 * (same lava-like properties and molten texture, see EpochFluidsClient), but have no block or
 * bucket: they only live in crucibles, vessels and molds.
 *
 * Their TFC data (melting point, heating, alloy, casting) is in data/epochcore/tfc and data/epochcore/recipe.
 *
 *  - molten_andesite        TFC andesite rocks melted at White heat (1400 °C)
 *  - molten_andesite_alloy  50% molten andesite + 50% zinc, cast in an ingot mold into Create's andesite alloy
 *  - molten_uranium, _titanium, _tungsten, _aluminium, _lead, _beryllium: from Epoch's ores (geology) and NTM's
 *    powders, cast in an ingot mold into NTM's ingots (data made by src/geology/gen_geology.py)
 */
public final class EpochFluids {

    private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, EpochCore.MODID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, EpochCore.MODID);

    /** Every molten metal below, in order; EpochFluidsClient gives each its texture. */
    public static final List<Molten> ALL = new ArrayList<>();

    public static final Molten MOLTEN_ANDESITE = new Molten("molten_andesite", 0xFF8F8F8A);
    public static final Molten MOLTEN_ANDESITE_ALLOY = new Molten("molten_andesite_alloy", 0xFFA7AD95);

    // NTM metals from Epoch's TFC ores (geology) and from the NTM powders TFC Ore Washing gives; cast into NTM ingots
    public static final Molten MOLTEN_URANIUM = new Molten("molten_uranium", 0xFF6B7A45);
    public static final Molten MOLTEN_TITANIUM = new Molten("molten_titanium", 0xFFC2C4CF);
    public static final Molten MOLTEN_TUNGSTEN = new Molten("molten_tungsten", 0xFF55555E);
    public static final Molten MOLTEN_ALUMINIUM = new Molten("molten_aluminium", 0xFFDDE2E6);
    public static final Molten MOLTEN_LEAD = new Molten("molten_lead", 0xFF5E6472);
    public static final Molten MOLTEN_BERYLLIUM = new Molten("molten_beryllium", 0xFFB3CCAA);

    private EpochFluids() {
    }

    public static void register(IEventBus modBus) {
        FLUID_TYPES.register(modBus);
        FLUIDS.register(modBus);
    }

    /** One molten metal: its fluid type, source and flowing fluid, and its colour (ARGB). */
    public static final class Molten {
        public final DeferredHolder<FluidType, FluidType> type;
        public final DeferredHolder<Fluid, BaseFlowingFluid.Source> source;
        public final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing;
        public final int color;

        private Molten(String name, int color) {
            this.color = color;
            ALL.add(this);
            this.type = FLUID_TYPES.register(name, () -> new FluidType(lavaLike("fluid.epochcore." + name)));
            // The fluids are built later, by the registry, through properties(): by then all three holders exist.
            this.source = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(properties()));
            this.flowing = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(properties()));
        }

        private BaseFlowingFluid.Properties properties() {
            return new BaseFlowingFluid.Properties(type, source, flowing).explosionResistance(100);
        }
    }

    /** Same properties as TFC's molten metals (TFCFluids.lavaLike). */
    private static FluidType.Properties lavaLike(String descriptionId) {
        return FluidType.Properties.create()
                .descriptionId(descriptionId)
                .rarity(Rarity.COMMON)
                .adjacentPathType(PathType.LAVA)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                .lightLevel(15)
                .density(3000)
                .viscosity(6000)
                .temperature(1300)
                .canConvertToSource(false)
                .canDrown(false)
                .canExtinguish(false)
                .canHydrate(false)
                .canPushEntity(false)
                .canSwim(false)
                .supportsBoating(false)
                .fallDistanceModifier(0);
    }
}
