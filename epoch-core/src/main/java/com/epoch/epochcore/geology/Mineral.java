package com.epoch.epochcore.geology;

import java.util.List;

/**
 * The minerals Epoch adds as TFC ores, each with the real TFC rocks it forms in.
 *
 * Every rock here is one of TFC's 21 rocks (tfc:rock/raw/<rock>). TFC has no granodiorite, so the minerals that
 * form in granodiorite use diorite, its closest TFC relative. Worldgen (rarity, depth, grades) is in
 * data/epochcore/worldgen/configured_feature/vein; what each one washes into is in data/epochcore/recipe/geology.
 */
public enum Mineral {
    URANINITE("uraninite", true, Rock.GRANITE, Rock.DIORITE, Rock.GNEISS),
    ILMENITE("ilmenite", false, Rock.GABBRO, Rock.BASALT, Rock.DIORITE),
    RUTILE("rutile", false, Rock.GNEISS, Rock.QUARTZITE, Rock.SLATE),
    MONAZITE("monazite", false, Rock.GRANITE, Rock.DIORITE, Rock.GNEISS),
    WOLFRAMITE("wolframite", false, Rock.GRANITE, Rock.DIORITE, Rock.QUARTZITE),
    SCHEELITE("scheelite", false, Rock.MARBLE, Rock.LIMESTONE, Rock.DOLOMITE),
    BAUXITE("bauxite", true, Rock.BASALT, Rock.GRANITE, Rock.RHYOLITE, Rock.CLAYSTONE),
    FLUORITE("fluorite", false, Rock.LIMESTONE, Rock.DOLOMITE, Rock.GRANITE),
    GALENA("galena", true, Rock.LIMESTONE, Rock.DOLOMITE, Rock.SHALE, Rock.CHERT),
    BERYL("beryl", false, Rock.GRANITE, Rock.GNEISS, Rock.QUARTZITE),
    BERTRANDITE("bertrandite", false, Rock.GRANITE, Rock.RHYOLITE, Rock.GNEISS),
    CHRYSOTILE("chrysotile", false, Rock.GABBRO, Rock.BASALT),
    BASTNASITE("bastnasite", false, Rock.GRANITE, Rock.RHYOLITE, Rock.GNEISS);

    public final String id;
    /** True when TFC Ore Washing already has this mineral's washing items (rocky_chunks_X and so on). */
    public final boolean washedByOreWashing;
    public final List<Rock> hosts;

    Mineral(String id, boolean washedByOreWashing, Rock... hosts) {
        this.id = id;
        this.washedByOreWashing = washedByOreWashing;
        this.hosts = List.of(hosts);
    }

    /** The TFC rocks used above, with TFC's hardness for ore in them (6.5 plus the rock category's modifier). */
    public enum Rock {
        GRANITE(0.2F), DIORITE(0.2F), GABBRO(0.2F),
        RHYOLITE(0F), BASALT(0F),
        QUARTZITE(-0.2F), SLATE(-0.2F), GNEISS(-0.2F), MARBLE(-0.2F),
        SHALE(-0.4F), CLAYSTONE(-0.4F), LIMESTONE(-0.4F), DOLOMITE(-0.4F), CHERT(-0.4F);

        public final String id = name().toLowerCase(java.util.Locale.ROOT);
        public final float oreHardness;

        Rock(float modifier) {
            this.oreHardness = 6.5F + modifier;
        }
    }

    public enum Grade {
        SMALL, POOR, NORMAL, RICH;

        public final String id = name().toLowerCase(java.util.Locale.ROOT);
    }
}
