package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.inventory.menu.ChargingStationMenu;
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class GeneratorEntity extends VehicleEntity implements MenuProvider {
   private static final int SLOT_FUEL = 0;
   private static final int SLOT_CHARGE = 1;
   private static final int MAX_DATA_COUNT = 4;
   public static final int MAX_ENERGY = 4000000;
   public static final int DEFAULT_FUEL_TIME = 1600;
   public static final int CHARGE_SPEED = 128;
   public static final int CHARGE_OTHER_SPEED = 100000;
   public static final int CHARGE_RADIUS = 8;
   private final NonNullList<ItemStack> generatorItems = NonNullList.withSize(2, ItemStack.EMPTY);
   private final EnergyStorage energyStorage = new EnergyStorage(4000000);
   private final ItemStackHandler itemHandler = new ItemStackHandler(2);
   public int fuelTick = 0;
   public int maxFuelTick = 1600;
   public boolean showRange = false;
   protected final ContainerEnergyData dataAccess = new ContainerEnergyData() {
      public long get(int index) {
         return switch (index) {
            case 0 -> GeneratorEntity.this.fuelTick;
            case 1 -> GeneratorEntity.this.maxFuelTick;
            case 2 -> GeneratorEntity.this.energyStorage.getEnergyStored();
            case 3 -> GeneratorEntity.this.showRange ? 1L : 0L;
            default -> 0L;
         };
      }

      public void set(int index, long value) {
         switch (index) {
            case 0:
               GeneratorEntity.this.fuelTick = (int)value;
               break;
            case 1:
               GeneratorEntity.this.maxFuelTick = (int)value;
               break;
            case 2:
               GeneratorEntity.this.energyStorage.receiveEnergy((int)value, false);
               break;
            case 3:
               GeneratorEntity.this.showRange = value == 1L;
         }
      }

      public int getCount() {
         return 4;
      }
   };

   public GeneratorEntity(EntityType<? extends GeneratorEntity> type, Level level) {
      super(type, level);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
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

   private void chargeEntity(EnergyStorage handler) {
      if (this.level() != null) {
         if (this.level().getGameTime() % 20L == 0L) {
            AABB searchBox = this.getBoundingBox().inflate(8.0);
            this.level().getEntitiesOfClass(Entity.class, searchBox).forEach(entity -> {
               IEnergyStorage cap = (IEnergyStorage)entity.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ENTITY, null);
               if (cap != null) {
                  if (cap.canReceive()) {
                     int charged = cap.receiveEnergy(Math.min(handler.getEnergyStored(), 2000000), false);
                     handler.extractEnergy(charged, false);
                  }
               }
            });
            this.setChanged();
         }
      }
   }

   private void chargeItemStack(EnergyStorage handler) {
      ItemStack stack = (ItemStack)this.generatorItems.get(1);
      if (!stack.isEmpty()) {
         IEnergyStorage cap = (IEnergyStorage)stack.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ITEM);
         if (cap != null) {
            if (cap.getEnergyStored() < cap.getMaxEnergyStored()) {
               int charged = cap.receiveEnergy(Math.min(100000, handler.getEnergyStored()), false);
               handler.extractEnergy(Math.min(charged, handler.getEnergyStored()), false);
            }

            this.setChanged();
         }
      }
   }

   private void chargeBlock(EnergyStorage handler) {
      if (this.level() != null) {
         BlockPos pos = new BlockPos((int)this.getX(), (int)this.getY(), (int)this.getZ());

         for (Direction dir : Direction.values()) {
            BlockPos target = pos.relative(dir);
            BlockEntity be = this.level().getBlockEntity(target);
            if (be != null) {
               IEnergyStorage cap = (IEnergyStorage)this.level()
                  .getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, target, be.getBlockState(), be, dir);
               if (cap != null && cap.canReceive() && cap.getEnergyStored() < cap.getMaxEnergyStored()) {
                  int received = cap.receiveEnergy(Math.min(handler.getEnergyStored(), 100000), false);
                  handler.extractEnergy(received, false);
                  be.setChanged();
                  this.setChanged();
               }
            }
         }
      }
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
         EnergyStorage handler = this.energyStorage;
         if (handler.getEnergyStored() > 0) {
            this.chargeEntity(handler);
         }

         if (handler.getEnergyStored() > 0) {
            this.chargeItemStack(handler);
         }

         if (handler.getEnergyStored() > 0) {
            this.chargeBlock(handler);
         }

         if (this.fuelTick > 0) {
            this.fuelTick--;
            if (handler.getEnergyStored() < handler.getMaxEnergyStored()) {
               handler.receiveEnergy(128, false);
            }
         } else if (!((ItemStack)this.generatorItems.get(0)).isEmpty()) {
            if (handler.getEnergyStored() >= handler.getMaxEnergyStored()) {
               return;
            }

            ItemStack fuel = (ItemStack)this.generatorItems.get(0);
            int burnTime = fuel.getBurnTime(RecipeType.SMELTING);
            IEnergyStorage itemEnergy = (IEnergyStorage)fuel.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ITEM);
            if (itemEnergy != null) {
               int toExtract = Math.min(100000, handler.getMaxEnergyStored() - handler.getEnergyStored());
               if (itemEnergy.canExtract() && handler.canReceive()) {
                  handler.receiveEnergy(itemEnergy.extractEnergy(toExtract, false), false);
               }

               this.setChanged();
            } else if (burnTime > 0) {
               this.fuelTick = burnTime;
               this.maxFuelTick = burnTime;
               if (fuel.hasCraftingRemainingItem()) {
                  if (fuel.getCount() <= 1) {
                     this.generatorItems.set(0, fuel.getCraftingRemainingItem());
                  } else {
                     ItemStack copy = fuel.getCraftingRemainingItem().copy();
                     copy.setCount(1);
                     ItemEntity itemEntity = new ItemEntity(this.level(), this.getX() + 0.5, this.getY() + 0.2, this.getZ() + 0.5, copy);
                     this.level().addFreshEntity(itemEntity);
                     fuel.shrink(1);
                  }
               } else {
                  fuel.shrink(1);
               }

               this.setChanged();
            } else {
               FoodProperties food = (FoodProperties)fuel.get(DataComponents.FOOD);
               if (food != null) {
                  int nutrition = food.nutrition();
                  float saturation = food.saturation() * 2.0F * nutrition;
                  int tick = nutrition * 80 + (int)(saturation * 200.0F);
                  if (fuel.hasCraftingRemainingItem()) {
                     tick += 400;
                  }

                  fuel.shrink(1);
                  this.fuelTick = tick;
                  this.maxFuelTick = tick;
                  this.setChanged();
               }
            }
         }
      }
   }

   protected void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Energy") && compound.contains("Energy")) {
         this.energyStorage.deserializeNBT(this.registryAccess(), compound.get("Energy"));
      }

      this.fuelTick = compound.getInt("FuelTick");
      this.maxFuelTick = compound.getInt("MaxFuelTick");
      this.showRange = compound.getBoolean("ShowRange");
      this.generatorItems.clear();

      for (int i = 0; i < 2; i++) {
         this.generatorItems.add(ItemStack.parseOptional(this.registryAccess(), compound.getCompound("Item" + i)));
      }
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.put("Energy", this.energyStorage.serializeNBT(this.registryAccess()));
      compound.putInt("FuelTick", this.fuelTick);
      compound.putInt("MaxFuelTick", this.maxFuelTick);
      compound.putBoolean("ShowRange", this.showRange);

      for (int i = 0; i < this.generatorItems.size(); i++) {
         compound.put("Item" + i, ((ItemStack)this.generatorItems.get(i)).save(this.registryAccess(), new CompoundTag()));
      }
   }

   public int getGeneratorContainerSize() {
      return this.generatorItems.size();
   }

   public boolean isGeneratorEmpty() {
      for (ItemStack stack : this.generatorItems) {
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getGeneratorItem(int slot) {
      return (ItemStack)this.generatorItems.get(slot);
   }

   public ItemStack removeGeneratorItem(int slot, int amount) {
      return ContainerHelper.removeItem(this.generatorItems, slot, amount);
   }

   public ItemStack removeGeneratorItemNoUpdate(int slot) {
      return ContainerHelper.takeItem(this.generatorItems, slot);
   }

   public void setGeneratorItem(int slot, ItemStack stack) {
      ItemStack itemstack = (ItemStack)this.generatorItems.get(slot);
      boolean flag = !stack.isEmpty() && ItemStack.isSameItemSameComponents(itemstack, stack);
      this.generatorItems.set(slot, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      if (slot == 0 && !flag) {
         this.setChanged();
      }
   }

   public void clearGeneratorContent() {
      this.generatorItems.clear();
   }

   public Component getDisplayName() {
      return Component.translatable("container.superbwarfare.charging_station");
   }

   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new ChargingStationMenu(containerId, playerInventory, new GeneratorEntity.GeneratorContainerBridge(this), this.dataAccess);
   }

   public EnergyStorage getEnergyStorage() {
      return this.energyStorage;
   }

   public static class GeneratorContainerBridge implements Container {
      private final GeneratorEntity entity;

      public GeneratorContainerBridge(GeneratorEntity entity) {
         this.entity = entity;
      }

      public int getContainerSize() {
         return this.entity.getGeneratorContainerSize();
      }

      public boolean isEmpty() {
         return this.entity.isGeneratorEmpty();
      }

      public ItemStack getItem(int slot) {
         return this.entity.getGeneratorItem(slot);
      }

      public ItemStack removeItem(int slot, int amount) {
         return this.entity.removeGeneratorItem(slot, amount);
      }

      public ItemStack removeItemNoUpdate(int slot) {
         return this.entity.removeGeneratorItemNoUpdate(slot);
      }

      public void setItem(int slot, ItemStack stack) {
         this.entity.setGeneratorItem(slot, stack);
      }

      public boolean stillValid(Player player) {
         return player.distanceToSqr(this.entity) <= 64.0;
      }

      public void clearContent() {
         this.entity.clearGeneratorContent();
      }

      public void setChanged() {
         this.entity.setChanged();
      }
   }
}
