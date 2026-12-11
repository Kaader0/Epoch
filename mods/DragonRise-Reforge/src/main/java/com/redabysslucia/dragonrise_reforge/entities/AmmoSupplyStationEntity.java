package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.redabysslucia.dragonrise_reforge.config.SupplyStationConfig;
import com.redabysslucia.dragonrise_reforge.config.SupplyStationDataLoader;
import com.redabysslucia.dragonrise_reforge.init.ModSounds;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

public class AmmoSupplyStationEntity extends VehicleEntity {
   private static final EntityDataAccessor<Float> SUPPLY_RANGE = SynchedEntityData.defineId(AmmoSupplyStationEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> NON_MAGAZINE_FILL_AMOUNT = SynchedEntityData.defineId(
      AmmoSupplyStationEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Integer> SUPPLY_INTERVAL = SynchedEntityData.defineId(AmmoSupplyStationEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SUPPLY_TIME = SynchedEntityData.defineId(AmmoSupplyStationEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> ACTIVE = SynchedEntityData.defineId(AmmoSupplyStationEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> SUPPLY_PROGRESS = SynchedEntityData.defineId(AmmoSupplyStationEntity.class, EntityDataSerializers.FLOAT);
   private static final float DEFAULT_SUPPLY_RANGE = 24.0F;
   private static final int DEFAULT_NON_MAGAZINE_FILL = 100;
   private static final int DEFAULT_SUPPLY_INTERVAL = 20;
   private static final int DEFAULT_SUPPLY_TIME = 160;
   private int tickCounter = 0;
   private int chargeTick = 0;
   private int chargeCooldown = 0;
   private int chargingSoundTimer = 0;
   private final Map<UUID, Float> trackedVehicleHealth = new HashMap<>();
   private static final int INTERRUPT_COOLDOWN = 10;
   private static final int CHARGING_SOUND_INTERVAL = 20;

   public AmmoSupplyStationEntity(EntityType<? extends AmmoSupplyStationEntity> type, Level level) {
      super(type, level);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SUPPLY_RANGE, 24.0F);
      builder.define(NON_MAGAZINE_FILL_AMOUNT, 100);
      builder.define(SUPPLY_INTERVAL, 20);
      builder.define(SUPPLY_TIME, 160);
      builder.define(ACTIVE, true);
      builder.define(SUPPLY_PROGRESS, 0.0F);
   }

   public boolean isPushable() {
      return false;
   }

   public void push(Entity entity) {
   }

   public float getMaxHealth() {
      return 2100.0F;
   }

   public float getMass() {
      return 1.1451419E9F;
   }

   public float getSupplyRange() {
      return (Float)this.entityData.get(SUPPLY_RANGE);
   }

   public void setSupplyRange(float range) {
      this.entityData.set(SUPPLY_RANGE, Math.max(1.0F, range));
   }

   public int getNonMagazineFillAmount() {
      return (Integer)this.entityData.get(NON_MAGAZINE_FILL_AMOUNT);
   }

   public void setNonMagazineFillAmount(int amount) {
      this.entityData.set(NON_MAGAZINE_FILL_AMOUNT, Math.max(1, amount));
   }

   public int getSupplyInterval() {
      return (Integer)this.entityData.get(SUPPLY_INTERVAL);
   }

   public void setSupplyInterval(int interval) {
      this.entityData.set(SUPPLY_INTERVAL, Math.max(1, interval));
   }

   public int getSupplyTime() {
      return (Integer)this.entityData.get(SUPPLY_TIME);
   }

   public void setSupplyTime(int time) {
      this.entityData.set(SUPPLY_TIME, Math.max(1, time));
   }

   public boolean isActive() {
      return (Boolean)this.entityData.get(ACTIVE);
   }

   public void setActive(boolean active) {
      this.entityData.set(ACTIVE, active);
   }

   public float getSupplyProgress() {
      return (Float)this.entityData.get(SUPPLY_PROGRESS);
   }

   private void setSupplyProgress(float progress) {
      this.entityData.set(SUPPLY_PROGRESS, Math.max(0.0F, Math.min(1.0F, progress)));
   }

   public boolean isCharging() {
      return this.getSupplyProgress() > 0.0F && this.getSupplyProgress() < 1.0F;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         Vec3 vel = this.getDeltaMovement();
         this.setDeltaMovement(vel.x * 0.85, vel.y, vel.z * 0.85);
         if (this.isActive()) {
            if (this.isCharging()) {
               this.tickCharge();
            } else if (this.chargeCooldown > 0) {
               this.chargeCooldown--;
            } else {
               this.tickCounter++;
               int interval = this.getSupplyInterval();
               if (interval <= 0) {
                  interval = 20;
               }

               if (this.tickCounter >= interval) {
                  this.tickCounter = 0;
                  this.startCharge();
               }
            }
         }
      }
   }

   private void tickCharge() {
      int totalTime = this.getSupplyTime();
      if (totalTime <= 0) {
         totalTime = 160;
      }

      this.chargeTick++;
      float progress = Math.min(1.0F, (float)this.chargeTick / totalTime);
      this.setSupplyProgress(progress);
      this.chargingSoundTimer--;
      if (this.chargingSoundTimer <= 0) {
         this.level().playSound(null, this.blockPosition(), (SoundEvent)ModSounds.SUPPLY_STATION_CHARGING.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
         this.chargingSoundTimer = 20;
      }

      if (!this.checkVehicleDamage() && this.checkTrackedVehiclesHavePlayer()) {
         if (progress >= 1.0F) {
            this.chargeTick = 0;
            this.trackedVehicleHealth.clear();
            this.chargingSoundTimer = 0;
            this.performSupply();
            this.setSupplyProgress(0.0F);
         }
      } else {
         this.cancelCharge();
      }
   }

   private boolean checkVehicleDamage() {
      for (Entry<UUID, Float> entry : this.trackedVehicleHealth.entrySet()) {
         VehicleEntity vehicle = this.findTrackedVehicle(entry.getKey());
         if (vehicle == null || !vehicle.isAlive()) {
            return true;
         }

         if (vehicle.getHealth() < entry.getValue()) {
            return true;
         }
      }

      return false;
   }

   private boolean checkTrackedVehiclesHavePlayer() {
      for (UUID uuid : this.trackedVehicleHealth.keySet()) {
         VehicleEntity vehicle = this.findTrackedVehicle(uuid);
         if (vehicle == null) {
            return false;
         }

         if (vehicle.getPassengers().stream().noneMatch(p -> p instanceof Player)) {
            return false;
         }
      }

      return true;
   }

   private VehicleEntity findTrackedVehicle(UUID uuid) {
      float range = this.getSupplyRange();
      AABB searchBox = this.getBoundingBox().inflate(range);
      List<VehicleEntity> vehicles = this.level().getEntitiesOfClass(VehicleEntity.class, searchBox, v -> v.isAlive() && v.getUUID().equals(uuid));
      return vehicles.isEmpty() ? null : vehicles.get(0);
   }

   private void cancelCharge() {
      this.chargeTick = 0;
      this.trackedVehicleHealth.clear();
      this.chargingSoundTimer = 0;
      this.setSupplyProgress(0.0F);
      this.chargeCooldown = 10;
   }

   private void startCharge() {
      List<VehicleEntity> vehicles = this.findNearbyVehicles();
      boolean anyNeedsAction = false;
      this.trackedVehicleHealth.clear();

      for (VehicleEntity vehicle : vehicles) {
         boolean needsSupply = this.vehicleNeedsSupply(vehicle);
         boolean needsHeal = this.vehicleNeedsHealing(vehicle);
         boolean needsBonus = this.vehicleNeedsBonusItem(vehicle);
         if (needsSupply || needsHeal || needsBonus) {
            anyNeedsAction = true;
            this.trackedVehicleHealth.put(vehicle.getUUID(), vehicle.getHealth());
         }
      }

      if (anyNeedsAction) {
         this.chargeTick = 0;
         this.setSupplyProgress(0.001F);
      }
   }

   private List<VehicleEntity> findNearbyVehicles() {
      float range = this.getSupplyRange();
      AABB searchBox = this.getBoundingBox().inflate(range);
      return this.level()
         .getEntitiesOfClass(
            VehicleEntity.class,
            searchBox,
            v -> v.isAlive() && v.distanceToSqr(this) <= range * range && v.getPassengers().stream().anyMatch(p -> p instanceof Player)
         );
   }

   private boolean vehicleNeedsSupply(VehicleEntity vehicle) {
      SupplyStationConfig config = SupplyStationDataLoader.getConfig();
      String vehicleId = this.getVehicleId(vehicle);
      SupplyStationConfig.ResupplyRule vehicleRule = config.getRuleForVehicle(vehicleId);

      for (int seat = 0; seat < vehicle.getMaxPassengers(); seat++) {
         SeatInfo seatInfo = vehicle.getSeat(seat);
         if (seatInfo != null) {
            List<String> weaponNames = seatInfo.weapons();
            if (weaponNames != null && !weaponNames.isEmpty()) {
               for (int weaponIdx = 0; weaponIdx < weaponNames.size(); weaponIdx++) {
                  GunData gunData = vehicle.getGunData(seat, weaponIdx);
                  if (gunData != null && !gunData.hasInfiniteBackupAmmo(vehicle)) {
                     List<AmmoConsumer> consumers = (List<AmmoConsumer>)gunData.get(GunProp.AMMO_CONSUMER);
                     if (consumers != null && !consumers.isEmpty()) {
                        for (AmmoConsumer consumer : consumers) {
                           if (this.checkWeaponNeedsSupply(vehicle, gunData, config, vehicleRule, consumer)) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private boolean vehicleNeedsHealing(VehicleEntity vehicle) {
      SupplyStationConfig config = SupplyStationDataLoader.getConfig();
      String vehicleId = this.getVehicleId(vehicle);
      SupplyStationConfig.ResupplyRule vehicleRule = config.getRuleForVehicle(vehicleId);
      float healPercent = vehicleRule.healPercent;
      if (healPercent <= 0.0F && vehicleRule != config.defaultRule) {
         healPercent = config.defaultRule.healPercent;
      }

      return healPercent <= 0.0F ? false : vehicle.getHealth() < vehicle.getMaxHealth();
   }

   private boolean vehicleNeedsBonusItem(VehicleEntity vehicle) {
      SupplyStationConfig config = SupplyStationDataLoader.getConfig();
      String vehicleId = this.getVehicleId(vehicle);
      SupplyStationConfig.ResupplyRule vehicleRule = config.getRuleForVehicle(vehicleId);
      String bonusItemId = config.getEffectiveBonusItem(vehicleRule);
      if (bonusItemId.isEmpty()) {
         return false;
      } else {
         ResourceLocation itemLocation = ResourceLocation.tryParse(bonusItemId);
         if (itemLocation == null) {
            return false;
         } else {
            Item bonusItem = (Item)BuiltInRegistries.ITEM.get(itemLocation);
            if (bonusItem == null) {
               return false;
            } else {
               int target = config.getEffectiveBonusItemCount(vehicleRule);
               int current = this.countBonusItem(vehicle, bonusItem);
               return current < target;
            }
         }
      }
   }

   private int countBonusItem(VehicleEntity vehicle, Item bonusItem) {
      IItemHandler handler = (IItemHandler)vehicle.getCapability(ItemHandler.ENTITY, null);
      if (handler == null) {
         return 0;
      } else {
         int total = 0;

         for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.getItem() == bonusItem) {
               total += stack.getCount();
            }
         }

         return total;
      }
   }

   private boolean checkWeaponNeedsSupply(
      VehicleEntity vehicle, GunData gunData, SupplyStationConfig config, SupplyStationConfig.ResupplyRule vehicleRule, AmmoConsumer consumer
   ) {
      String ammoKey = this.getAmmoKey(consumer);
      if (ammoKey.isEmpty()) {
         return false;
      } else if (config.isPackageBasedMode(vehicleRule, ammoKey)) {
         SupplyStationConfig.AmmoTypeRule ammoRule = config.getAmmoRule(vehicleRule, ammoKey);
         String customItemId = ammoRule.customItem;
         if (customItemId != null && !customItemId.isEmpty()) {
            ResourceLocation itemLocation = ResourceLocation.tryParse(customItemId);
            if (itemLocation == null) {
               return false;
            } else {
               Item customItem = (Item)BuiltInRegistries.ITEM.get(itemLocation);
               if (customItem == null) {
                  return false;
               } else {
                  int current = this.countBonusItem(vehicle, customItem);
                  int target = Math.max(1, ammoRule.customItemCount);
                  return current < target;
               }
            }
         } else {
            return false;
         }
      } else if (config.isMagazineMode(vehicleRule, ammoKey) && (Integer)gunData.get(GunProp.MAGAZINE) > 0) {
         int magazine = (Integer)gunData.get(GunProp.MAGAZINE);
         int currentAmmo = gunData.ammo.get();
         int backupAmmo = this.countBackupAmmoForConsumer(vehicle, gunData, consumer);
         return currentAmmo + backupAmmo < magazine;
      } else {
         SupplyStationConfig.AmmoTypeRule ammoRule = config.getAmmoRule(vehicleRule, ammoKey);
         int target = ammoRule.fixedAmount > 0 ? ammoRule.fixedAmount : this.getNonMagazineFillAmount();
         int currentBackup = this.countBackupAmmoForConsumer(vehicle, gunData, consumer);
         boolean isSelected = consumer == gunData.selectedAmmoConsumer();
         int currentLoaded = isSelected ? gunData.ammo.get() : 0;
         return currentLoaded + currentBackup < target;
      }
   }

   private void performSupply() {
      SupplyStationConfig config = SupplyStationDataLoader.getConfig();

      for (VehicleEntity vehicle : this.findNearbyVehicles()) {
         this.resupplyVehicle(vehicle);
         this.healVehicle(vehicle, config);
         this.supplyBonusItem(vehicle, config);
      }

      this.level().playSound(null, this.blockPosition(), (SoundEvent)ModSounds.SUPPLY_STATION_COMPLETE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
   }

   private void healVehicle(VehicleEntity vehicle, SupplyStationConfig config) {
      String vehicleId = this.getVehicleId(vehicle);
      SupplyStationConfig.ResupplyRule vehicleRule = config.getRuleForVehicle(vehicleId);
      float healPercent = vehicleRule.healPercent;
      if (healPercent <= 0.0F && vehicleRule != config.defaultRule) {
         healPercent = config.defaultRule.healPercent;
      }

      if (!(healPercent <= 0.0F)) {
         float maxHealth = vehicle.getMaxHealth();
         float currentHealth = vehicle.getHealth();
         if (!(currentHealth >= maxHealth)) {
            float healAmount = maxHealth * healPercent / 100.0F;
            float newHealth = Math.min(maxHealth, currentHealth + healAmount);
            vehicle.setHealth(newHealth);
         }
      }
   }

   private void supplyBonusItem(VehicleEntity vehicle, SupplyStationConfig config) {
      String vehicleId = this.getVehicleId(vehicle);
      SupplyStationConfig.ResupplyRule vehicleRule = config.getRuleForVehicle(vehicleId);
      String bonusItemId = config.getEffectiveBonusItem(vehicleRule);
      if (!bonusItemId.isEmpty()) {
         ResourceLocation itemLocation = ResourceLocation.tryParse(bonusItemId);
         if (itemLocation != null) {
            Item bonusItem = (Item)BuiltInRegistries.ITEM.get(itemLocation);
            if (bonusItem != null) {
               int target = config.getEffectiveBonusItemCount(vehicleRule);
               int current = this.countBonusItem(vehicle, bonusItem);
               int toAdd = target - current;
               if (toAdd > 0) {
                  IItemHandler handler = (IItemHandler)vehicle.getCapability(ItemHandler.ENTITY);
                  if (handler != null) {
                     ItemStack stack = new ItemStack(bonusItem, toAdd);
                     InventoryTool.insertItem(handler, stack, toAdd);
                  }
               }
            }
         }
      }
   }

   private String getVehicleId(VehicleEntity vehicle) {
      ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType());
      return key != null ? key.toString() : "";
   }

   private String getAmmoKey(AmmoConsumer consumer) {
      if (consumer == null) {
         return "";
      } else {
         ItemStack stack = consumer.stack();
         if (stack.isEmpty()) {
            return "";
         } else {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            return key != null ? key.toString() : "";
         }
      }
   }

   private int countBackupAmmoForConsumer(VehicleEntity vehicle, GunData gunData, AmmoConsumer consumer) {
      IItemHandler handler = (IItemHandler)vehicle.getCapability(ItemHandler.ENTITY, null);
      if (handler == null) {
         return 0;
      } else {
         int itemCount = consumer.count(gunData, handler);
         int loadAmount = consumer.getLoadAmount();
         return itemCount * loadAmount;
      }
   }

   private boolean resupplyVehicle(VehicleEntity vehicle) {
      SupplyStationConfig config = SupplyStationDataLoader.getConfig();
      String vehicleId = this.getVehicleId(vehicle);
      SupplyStationConfig.ResupplyRule vehicleRule = config.getRuleForVehicle(vehicleId);
      int globalFallbackFill = this.getNonMagazineFillAmount();
      boolean anyResupplied = false;

      for (int seat = 0; seat < vehicle.getMaxPassengers(); seat++) {
         SeatInfo seatInfo = vehicle.getSeat(seat);
         if (seatInfo != null) {
            List<String> weaponNames = seatInfo.weapons();
            if (weaponNames != null && !weaponNames.isEmpty()) {
               for (int weaponIdx = 0; weaponIdx < weaponNames.size(); weaponIdx++) {
                  GunData gunData = vehicle.getGunData(seat, weaponIdx);
                  if (gunData != null && !gunData.hasInfiniteBackupAmmo(vehicle)) {
                     List<AmmoConsumer> consumers = (List<AmmoConsumer>)gunData.get(GunProp.AMMO_CONSUMER);
                     if (consumers != null && !consumers.isEmpty()) {
                        for (AmmoConsumer consumer : consumers) {
                           if (this.resupplyWeapon(vehicle, gunData, config, vehicleRule, globalFallbackFill, consumer)) {
                              anyResupplied = true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return anyResupplied;
   }

   private boolean resupplyWeapon(
      VehicleEntity vehicle,
      GunData gunData,
      SupplyStationConfig config,
      SupplyStationConfig.ResupplyRule vehicleRule,
      int globalFallbackFill,
      AmmoConsumer consumer
   ) {
      String ammoKey = this.getAmmoKey(consumer);
      if (ammoKey.isEmpty()) {
         return false;
      } else if (config.isPackageBasedMode(vehicleRule, ammoKey)) {
         return this.resupplyPackageWeapon(vehicle, gunData, config.getAmmoRule(vehicleRule, ammoKey));
      } else {
         return config.isMagazineMode(vehicleRule, ammoKey) && gunData.get(GunProp.MAGAZINE) > 0
            ? this.resupplyMagazineWeapon(vehicle, gunData, ammoKey, consumer)
            : this.resupplyFixedWeapon(vehicle, gunData, config, vehicleRule, ammoKey, globalFallbackFill, consumer);
      }
   }

   private boolean resupplyMagazineWeapon(VehicleEntity vehicle, GunData gunData, String ammoKey, AmmoConsumer consumer) {
      int magazine = (Integer)gunData.get(GunProp.MAGAZINE);
      int currentAmmo = gunData.ammo.get();
      int backupAmmo = this.countBackupAmmoForConsumer(vehicle, gunData, consumer);
      int totalAmmo = currentAmmo + backupAmmo;
      if (totalAmmo >= magazine) {
         return false;
      } else {
         int ammoNeeded = magazine - totalAmmo;
         if (ammoNeeded <= 0) {
            return false;
         } else {
            this.supplyBackupAmmoToVehicle(vehicle, ammoNeeded, consumer);
            return true;
         }
      }
   }

   private boolean resupplyFixedWeapon(
      VehicleEntity vehicle,
      GunData gunData,
      SupplyStationConfig config,
      SupplyStationConfig.ResupplyRule vehicleRule,
      String ammoKey,
      int globalFallbackFill,
      AmmoConsumer consumer
   ) {
      SupplyStationConfig.AmmoTypeRule ammoRule = config.getAmmoRule(vehicleRule, ammoKey);
      int fillAmount = ammoRule.fixedAmount > 0 ? ammoRule.fixedAmount : globalFallbackFill;
      int currentBackup = this.countBackupAmmoForConsumer(vehicle, gunData, consumer);
      boolean isSelected = consumer == gunData.selectedAmmoConsumer();
      int currentLoaded = isSelected ? gunData.ammo.get() : 0;
      int totalAmmo = currentBackup + currentLoaded;
      if (totalAmmo >= fillAmount) {
         return false;
      } else {
         int ammoToAdd = fillAmount - totalAmmo;
         this.supplyBackupAmmoToVehicle(vehicle, ammoToAdd, consumer);
         return true;
      }
   }

   private boolean resupplyPackageWeapon(VehicleEntity vehicle, GunData gunData, SupplyStationConfig.AmmoTypeRule ammoRule) {
      String customItemId = ammoRule.customItem;
      if (customItemId != null && !customItemId.isEmpty()) {
         ResourceLocation itemLocation = ResourceLocation.tryParse(customItemId);
         if (itemLocation == null) {
            return false;
         } else {
            Item customItem = (Item)BuiltInRegistries.ITEM.get(itemLocation);
            if (customItem == null) {
               return false;
            } else {
               int target = Math.max(1, ammoRule.customItemCount);
               int current = this.countBonusItem(vehicle, customItem);
               int toAdd = target - current;
               if (toAdd <= 0) {
                  return false;
               } else {
                  IItemHandler handler = (IItemHandler)vehicle.getCapability(ItemHandler.ENTITY, null);
                  if (handler == null) {
                     return false;
                  } else {
                     ItemStack stack = new ItemStack(customItem, toAdd);
                     int inserted = InventoryTool.insertItem(handler, stack, toAdd);
                     if (inserted < toAdd) {
                        int remaining = toAdd - inserted;
                        stack.setCount(remaining);
                        InventoryTool.insertItem(handler, stack, remaining);
                     }

                     return inserted > 0;
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   private void supplyBackupAmmoToVehicle(VehicleEntity vehicle, int ammoAmount, AmmoConsumer consumer) {
      int loadAmount = consumer.getLoadAmount();
      if (loadAmount <= 0) {
         loadAmount = 1;
      }

      int itemsNeeded = (ammoAmount + loadAmount - 1) / loadAmount;
      if (itemsNeeded > 0) {
         IItemHandler handler = (IItemHandler)vehicle.getCapability(ItemHandler.ENTITY);
         if (handler != null) {
            ItemStack ammoStack = consumer.stack().copy();
            if (!ammoStack.isEmpty()) {
               int inserted = InventoryTool.insertItem(handler, ammoStack, itemsNeeded);
               if (inserted < itemsNeeded) {
                  int remaining = itemsNeeded - inserted;
                  ammoStack.setCount(remaining);
                  InventoryTool.insertItem(handler, ammoStack, remaining);
               }
            }
         }
      }
   }

   protected void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("SupplyRange")) {
         this.setSupplyRange(compound.getFloat("SupplyRange"));
      }

      if (compound.contains("NonMagazineFillAmount")) {
         this.setNonMagazineFillAmount(compound.getInt("NonMagazineFillAmount"));
      }

      if (compound.contains("SupplyInterval")) {
         this.setSupplyInterval(compound.getInt("SupplyInterval"));
      }

      if (compound.contains("SupplyTime")) {
         this.setSupplyTime(compound.getInt("SupplyTime"));
      }

      if (compound.contains("Active")) {
         this.setActive(compound.getBoolean("Active"));
      }

      if (compound.contains("TickCounter")) {
         this.tickCounter = compound.getInt("TickCounter");
      }

      if (compound.contains("ChargeTick")) {
         this.chargeTick = compound.getInt("ChargeTick");
      }

      if (compound.contains("ChargeCooldown")) {
         this.chargeCooldown = compound.getInt("ChargeCooldown");
      }
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("SupplyRange", this.getSupplyRange());
      compound.putInt("NonMagazineFillAmount", this.getNonMagazineFillAmount());
      compound.putInt("SupplyInterval", this.getSupplyInterval());
      compound.putInt("SupplyTime", this.getSupplyTime());
      compound.putBoolean("Active", this.isActive());
      compound.putInt("TickCounter", this.tickCounter);
      compound.putInt("ChargeTick", this.chargeTick);
      compound.putInt("ChargeCooldown", this.chargeCooldown);
   }
}
