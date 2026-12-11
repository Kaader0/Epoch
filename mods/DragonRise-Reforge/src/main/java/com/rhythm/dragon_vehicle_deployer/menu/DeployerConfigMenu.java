package com.rhythm.dragon_vehicle_deployer.menu;

import com.rhythm.dragon_vehicle_deployer.DragonVehicleDeployer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class DeployerConfigMenu extends AbstractContainerMenu {
   private final BlockPos pos;
   private final ContainerData data;

   public DeployerConfigMenu(int windowId, Inventory inv, BlockPos pos) {
      this(windowId, inv, pos, new SimpleContainerData(3));
   }

   public DeployerConfigMenu(int windowId, Inventory inv, BlockPos pos, ContainerData data) {
      super((MenuType)ModMenuTypes.DEPLOYER_CONFIG_MENU.get(), windowId);
      this.pos = pos;
      this.data = data;
      this.addDataSlots(data);
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public int getSpawnIntervalSeconds() {
      return this.data.get(0);
   }

   public boolean isAutoSpawnEnabled() {
      return this.data.get(1) != 0;
   }

   public int getIdleClearTimeoutSeconds() {
      return this.data.get(2);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return player.distanceToSqr(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0
         && player.level().getBlockState(this.pos).is((Block)DragonVehicleDeployer.VEHICLE_DEPLOYER_BLOCK.get());
   }
}
