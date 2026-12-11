package com.redabysslucia.dragonrise_reforge.datagen;

import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Builder;
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Entry;
import com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Type;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.redabysslucia.dragonrise_reforge.datagen.base.SbwWreckageLootProvider;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModWreckageLootProvider extends SbwWreckageLootProvider {
   public ModWreckageLootProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
      super(output, existingFileHelper);
   }

   @Override
   public void generate() {
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZTZ99A.get(), this.createTankLoot(6, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZTZ99BH.get(), this.createTankLoot(8, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M1A2SEPV2.get(), this.createTankLoot(6, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.T80.get(), this.createTankLoot(5, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.T80B.get(), this.createTankLoot(5, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.AMX56.get(), this.createTankLoot(6, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.T90MH.get(), this.createTankLoot(6, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.L1A2.get(), this.createTankLoot(6, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.VT4A1.get(), this.createTankLoot(5, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.VT4B.get(), this.createTankLoot(5, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZTZ59A.get(), this.createTankLoot(4, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.T3476.get(), this.createTankLoot(3, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.IS2.get(), this.createTankLoot(4, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.TIGER.get(), this.createTankLoot(4, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.PANZER4.get(), this.createTankLoot(3, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M4A2.get(), this.createTankLoot(3, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M4A2105.get(), this.createTankLoot(3, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.SILVERHAND_MK_IV.get(), this.createTankLoot(6, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.K1A1.get(), this.createTankLoot(6, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZTQ15.get(), this.createLightTankLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M10BOOKER.get(), this.createLightTankLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M1296.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M1128.get(), this.createLightTankLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.BA10.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.T26B.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.KV2.get(), this.createTankLoot(5, 1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.LCM.get(), this.createLightVehicleLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.R2S25M.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.BMP3.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.BMPT72.get(), this.createLightTankLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZBD04A.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZBL08.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.CM34.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.CV90.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M3A3.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M3Stuart.get(), this.createLightTankLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.CSK181.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.BMD4M.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.LVT.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZLT_11.get(), this.createLightVehicleLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.SD905.get(), this.createLightVehicleLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.S2S38.get(), this.createArtilleryLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZSU234.get(), this.createArtilleryLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.AA625E.get(), this.createArtilleryLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.PROJECT640.get(), this.createArtilleryLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.WLHGZU23.get(), this.createArtilleryLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.WLSC.get(), this.createArtilleryLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.SX1.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.FAVA.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.PZBJY.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.STRV103.get(), this.createLightVehicleLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.type3.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.type97.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.type97Q.get(), this.createLightVehicleLoot(2));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.TOYOTASEIKI.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.motuo.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.SHIELD.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.MK19.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.ZU23.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.DSHK.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.SPG9.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.M2.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.qjz89.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.AKM.get(), this.createLightVehicleLoot(1));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.AH64.get(), this.createHelicopterLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.Z10A.get(), this.createHelicopterLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.Z10ME.get(), this.createHelicopterLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.EC665.get(), this.createHelicopterLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.KA50.get(), this.createHelicopterLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.Z9.get(), this.createHelicopterLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.NH90.get(), this.createHelicopterLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.Z20.get(), this.createHelicopterLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.UH60.get(), this.createHelicopterLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J10.get(), this.createAircraftLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J10C.get(), this.createAircraftLoot(6));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J11.get(), this.createAircraftLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J15T.get(), this.createAircraftLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J16.get(), this.createAircraftLoot(6));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J20.get(), this.createAircraftLoot(8));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J20VTOL.get(), this.createAircraftLoot(8));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J35.get(), this.createAircraftLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.J8.get(), this.createAircraftLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.JF17.get(), this.createAircraftLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.JAS39E.get(), this.createAircraftLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.Q5.get(), this.createAircraftLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.F14.get(), this.createAircraftLoot(6));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.F16C.get(), this.createAircraftLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.F4U.get(), this.createAircraftLoot(3));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.REFALE.get(), this.createAircraftLoot(5));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.REFALEAA.get(), this.createAircraftLoot(6));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.AV8B.get(), this.createAircraftLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.syy651.get(), this.createAircraftLoot(4));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.HYR0.get(), this.createAircraftLoot(6));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.CYBORG_TANK.get(), this.createSpecialLoot(8));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.TJGC.get(), this.createSpecialLoot(6));
      this.add((EntityType<? extends VehicleEntity>)ModEntities.TEST.get(), this.createDefaultLoot());
      this.add((EntityType<? extends VehicleEntity>)ModEntities.SPACEBAG.get(), this.createDefaultLoot());
      this.add((EntityType<? extends VehicleEntity>)ModEntities.CAMEL.get(), this.createDefaultLoot());
      this.add((EntityType<? extends VehicleEntity>)ModEntities.NPDS114.get(), this.createDefaultLoot());
      this.add((EntityType<? extends VehicleEntity>)ModEntities.NPDS514.get(), this.createDefaultLoot());
      this.add((EntityType<? extends VehicleEntity>)ModEntities.NPDS810.get(), this.createDefaultLoot());
      this.add((EntityType<? extends VehicleEntity>)ModEntities.TESTSHIP.get(), this.createDefaultLoot());
   }

   private Builder createTankLoot(int steelAmount, int moduleLevel) {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 1.0));
      if (moduleLevel >= 1) {
         pool1.addEntry(new Entry((Item)ModItems.MEDIUM_ARMAMENT_MODULE.get(), 1, 0.5));
      }

      if (moduleLevel >= 2) {
         pool1.addEntry(new Entry((Item)ModItems.HEAVY_ARMAMENT_MODULE.get(), 1, 0.3));
      }

      pool1.addEntry(new Entry((Item)ModItems.TRACK.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.MEDIUM_BATTERY_PACK.get(), 1, 0.2));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 0.5));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder turretPool = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.TURRET_ONLY
      );
      turretPool.source(ModDamageTypes.REPAIR_TOOL);
      turretPool.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), Math.max(1, steelAmount / 2), 1.0));
      if (moduleLevel >= 1) {
         turretPool.addEntry(new Entry((Item)ModItems.MEDIUM_ARMAMENT_MODULE.get(), 1, 0.5));
      }

      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder turretPool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.TURRET_ONLY
      );
      turretPool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), Math.max(1, steelAmount / 2), 0.5));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder vehiclePool = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.VEHICLE_ONLY
      );
      vehiclePool.source(ModDamageTypes.REPAIR_TOOL);
      vehiclePool.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), Math.max(1, steelAmount / 2), 1.0));
      vehiclePool.addEntry(new Entry((Item)ModItems.TRACK.get(), 1, 0.5));
      vehiclePool.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      vehiclePool.addEntry(new Entry((Item)ModItems.MEDIUM_BATTERY_PACK.get(), 1, 0.2));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder vehiclePool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.VEHICLE_ONLY
      );
      vehiclePool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), Math.max(1, steelAmount / 2), 0.5));
      builder.addPool(turretPool.build());
      builder.addPool(turretPool2.build());
      builder.addPool(vehiclePool.build());
      builder.addPool(vehiclePool2.build());
      return builder;
   }

   private Builder createLightTankLoot(int steelAmount) {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 1.0));
      pool1.addEntry(new Entry((Item)ModItems.LIGHT_ARMAMENT_MODULE.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.WHEEL.get(), 2, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.MEDIUM_BATTERY_PACK.get(), 1, 0.2));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 0.5));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      return builder;
   }

   private Builder createArtilleryLoot(int steelAmount) {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 1.0));
      pool1.addEntry(new Entry((Item)ModItems.CANNON_CORE.get(), 2, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.TRACK.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 0.5));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      return builder;
   }

   private Builder createHelicopterLoot(int steelAmount) {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 1.0));
      pool1.addEntry(new Entry((Item)ModItems.MEDIUM_ARMAMENT_MODULE.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_PROPELLER.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_BATTERY_PACK.get(), 1, 0.5));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 0.5));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      return builder;
   }

   private Builder createAircraftLoot(int steelAmount) {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 1.0));
      pool1.addEntry(new Entry((Item)ModItems.HEAVY_ARMAMENT_MODULE.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_PROPELLER.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_BATTERY_PACK.get(), 1, 0.5));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 0.5));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      return builder;
   }

   private Builder createSpecialLoot(int steelAmount) {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 1.0));
      pool1.addEntry(new Entry((Item)ModItems.HEAVY_ARMAMENT_MODULE.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LASER_UNIT.get(), 4, 0.5));
      pool1.addEntry(new Entry(Items.NETHERITE_BLOCK, 2, 0.3));
      pool1.addEntry(new Entry((Item)ModItems.CEMENTED_CARBIDE_BLOCK.get(), 4, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_BATTERY_PACK.get(), 1, 0.5));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 0.5));
      pool2.addEntry(new Entry(Items.NETHERITE_BLOCK, 1, 0.15));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      return builder;
   }

   private Builder createLightVehicleLoot(int steelAmount) {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 1.0));
      pool1.addEntry(new Entry((Item)ModItems.WHEEL.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.LARGE_MOTOR.get(), 1, 0.5));
      pool1.addEntry(new Entry((Item)ModItems.SMALL_BATTERY_PACK.get(), 1, 0.2));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), steelAmount, 0.5));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      return builder;
   }

   private Builder createDefaultLoot() {
      Builder builder = new Builder();
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool1 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool1.source(ModDamageTypes.REPAIR_TOOL);
      pool1.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), 1, 1.0));
      com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder pool2 = new com.atsuishio.superbwarfare.data.loot.WreckageLootData.Pool.Builder(
         1, "@Default", Type.COMPLETE
      );
      pool2.addEntry(new Entry((Item)ModItems.STEEL_BLOCK.get(), 1, 0.2));
      builder.addPool(pool1.build());
      builder.addPool(pool2.build());
      return builder;
   }
}
