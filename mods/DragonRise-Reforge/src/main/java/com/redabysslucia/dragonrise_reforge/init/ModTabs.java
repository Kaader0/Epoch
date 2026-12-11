package com.redabysslucia.dragonrise_reforge.init;

import com.atsuishio.superbwarfare.item.container.ContainerBlockItem;
import com.rhythm.dragon_vehicle_deployer.DragonVehicleDeployer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModTabs {
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "dragonrise_reforge");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MBT_TAB = TABS.register(
      "dragonrise_reforge",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("item_group.dragonrise_reforge.title"))
         .icon(() -> new ItemStack((ItemLike)ModItems.TAB_ICON.get()))
         .displayItems((param, output) -> {
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZTZ99A.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZTZ99AH.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZTQ15.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.VT4A1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.VT4B.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZTZ59A.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.TYPE100.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZTD05.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZTZ96A.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZBD05.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZBD04A.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZSD89A.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZSD89A_COVERED.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZBL08.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZLT_11.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CSK181.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CM34.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AA625E.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.SX1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.MV3.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.MV3_ARMED.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.MV3_SUPPLY.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.Z10A.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.Z10ME.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.Z20.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.Z9.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J20.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J20VTOL.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J35.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J16.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J15T.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J11.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J10C.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J10.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.JF17.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.J8.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.Q5.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.SHUANGWEIXIE.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.T90MH.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.T80.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.T80B.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.T72B3.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CHONMAHO5.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.BMPT72.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.BMP3.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.BMD4M.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.R2S25M.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.PROJECT640.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AKM.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.BRDM2.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.URAL4320_ZU23.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.URAL4320.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.URAL4320_SUPPLY.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.S2S38.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.TUNGUSKA.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZSU234.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.KA50.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.MI24V.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.MI24P.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M1A2SEPV2.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M1A2SEPV1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M1A1HC.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M10BOOKER.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AAV7A1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AAVC7C1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M3A3.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M113.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M1126.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M1128.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M1296.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M270.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.HUMVEE.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.HUMVEETOW.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.FAVA.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AH64.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AH1F.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.UH60.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AC130.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.F14.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.F15E.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.F16C.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AV8B.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.FA18E.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.AMX56.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.EC665.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.REFALE.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.REFALEAA.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.L1A2.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.LEOPARD2A4.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.FLARAKPZ1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CHALLENGER_DS.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.STRV103.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CV90.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.JAS39E.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.NH90.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.K1A1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.TJGC.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.HYR0.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CYBORG_TANK.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.DARKBEAR.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.SILVERHAND_MK_IV.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.WLHGZU23.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.WLSC.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.PZBJY.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.TOYOTASEIKI.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.motuo.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.NPDS114.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.NPDS514.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.NPDS810.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.syy651.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.IK_LOCUST.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.IK_FIGHTCAT.get()));
         })
         .build()
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WW2_TAB = TABS.register(
      "ww2_tab",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("item_group.dragonrise_reforge.ww2title"))
         .icon(() -> new ItemStack((ItemLike)ModItems.WW2_TAB_ICON.get()))
         .displayItems((param, output) -> {
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.IS2.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.T3485.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.KV1.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.T3476.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.KV2.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.T26B.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.BA10.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.MAUS.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.TIGER.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.PANZER4.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.PERSHING.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M4A2105.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M4A2.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.M3Stuart.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.LVT.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.LCM.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.F4U.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.COMET.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CHURCHILL_VII.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.MARKV.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.CAMEL.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.type97Q.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.type97.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.type3.get()));
            output.accept(ContainerBlockItem.createInstance((EntityType)ModEntities.ZSD89A_COVERED.get()));
         })
         .build()
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MISC_TAB = TABS.register(
      "misc_tab",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("item_group.dragonrise_reforge.misc_tab.title"))
         .icon(() -> new ItemStack((ItemLike)ModItems.MISC_ICON.get()))
         .displayItems((param, output) -> {
            output.accept((ItemLike)ModItems.MK19_DEPLOYER.get());
            output.accept((ItemLike)ModItems.IED.get());
            output.accept((ItemLike)ModItems.PHONE.get());
            output.accept((ItemLike)ModItems.ZU23_DEPLOYER.get());
            output.accept((ItemLike)ModItems.HJ8_DEPLOYER.get());
            output.accept((ItemLike)ModItems.R9M133_DEPLOYER.get());
            output.accept((ItemLike)ModItems.qjz89_DEPLOYER.get());
            output.accept((ItemLike)ModItems.DSHK_DEPLOYER.get());
            output.accept((ItemLike)ModItems.M2_DEPLOYER.get());
            output.accept((ItemLike)ModItems.SPG9_DEPLOYER.get());
            output.accept((ItemLike)ModItems.SHIELD_DEPLOYER.get());
            output.accept((ItemLike)ModItems.AMMO_SUPPLY_STATION_DEPLOYER.get());
            output.accept((ItemLike)DragonVehicleDeployer.VEHICLE_DEPLOYER_BLOCK_ITEM.get());
            output.accept((ItemLike)ModItems.CNCHEST.get());
            output.accept((ItemLike)ModItems.CN21.get());
            output.accept((ItemLike)ModItems.CNFAST.get());
            output.accept((ItemLike)ModItems.MSV_CHEST.get());
            output.accept((ItemLike)ModItems.ALJIN_HELMET.get());
            output.accept((ItemLike)ModItems.GORKA3.get());
            output.accept((ItemLike)ModItems.GORKA3_LEGGINGS.get());
            output.accept((ItemLike)ModItems.MED21_CHEST.get());
            output.accept((ItemLike)ModItems.T21_HELMET.get());
            output.accept((ItemLike)ModItems.FAST_HELMET.get());
            output.accept((ItemLike)ModItems.SNIPER21_HELMET.get());
            output.accept((ItemLike)ModItems.PANTS21.get());
            output.accept((ItemLike)ModItems.MSV_PANTS.get());
            output.accept((ItemLike)ModItems.DESERT07_HELMET.get());
            output.accept((ItemLike)ModItems.DESERT07_CHEST.get());
            output.accept((ItemLike)ModItems.DESERT07_PANTS.get());
            output.accept((ItemLike)ModItems.OCEAN07_HELMET.get());
            output.accept((ItemLike)ModItems.OCEAN07_CHEST.get());
            output.accept((ItemLike)ModItems.OCEAN07_PANTS.get());
            output.accept((ItemLike)ModItems.UN_HELMET.get());
            output.accept((ItemLike)ModItems.KR06_HELMET.get());
            output.accept((ItemLike)ModItems.KR06_CHEST.get());
            output.accept((ItemLike)ModItems.KR06_PANTS.get());
            output.accept((ItemLike)ModItems.JUNGLE07_HELMET.get());
            output.accept((ItemLike)ModItems.JUNGLE07_CHEST.get());
            output.accept((ItemLike)ModItems.JUNGLE07_PANTS.get());
            output.accept((ItemLike)ModItems.JUNGLE07_MEDIC_HELMET.get());
            output.accept((ItemLike)ModItems.JUNGLE07_MEDIC_CHEST.get());
            output.accept((ItemLike)ModItems.JUNGLE07_MEDIC_PANTS.get());
            output.accept((ItemLike)ModItems.UKRAINIAN_SOLDIER_HELMET.get());
            output.accept((ItemLike)ModItems.UKRAINIAN_SOLDIER_CHEST.get());
            output.accept((ItemLike)ModItems.UKRAINIAN_SOLDIER_PANTS.get());
            output.accept((ItemLike)ModItems.CHINESE_DESERT_HELMET.get());
            output.accept((ItemLike)ModItems.CHINESE_DESERT_CHEST.get());
            output.accept((ItemLike)ModItems.CHINESE_DESERT_PANTS.get());
            output.accept((ItemLike)ModItems.RUSSIAN_SOLDIER_HELMET.get());
            output.accept((ItemLike)ModItems.RUSSIAN_SOLDIER_CHEST.get());
            output.accept((ItemLike)ModItems.RUSSIAN_SOLDIER_PANTS.get());
            output.accept((ItemLike)ModItems.SPRAY_CAN.get());
            output.accept((ItemLike)ModItems.CLUSTER_CHARGE.get());
            output.accept((ItemLike)ModItems.R6_DRONE.get());
            output.accept((ItemLike)ModItems.ATTACK_DRONE.get());
            output.accept((ItemLike)ModItems.SIGNAL_FLARE.get());
            output.accept((ItemLike)ModItems.SIGNAL_GUN.get());
            output.accept((ItemLike)ModItems.KEVLAR.get());
            output.accept((ItemLike)ModItems.PAK40_DEPLOYER.get());
         })
         .build()
   );
}
