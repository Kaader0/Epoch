package com.rhythm.dragon_vehicle_deployer.block.entity;

import com.rhythm.dragon_vehicle_deployer.Config;
import com.rhythm.dragon_vehicle_deployer.DragonVehicleDeployer;
import com.rhythm.dragon_vehicle_deployer.block.VehicleDeployerBlock;
import com.rhythm.dragon_vehicle_deployer.menu.DeployerConfigMenu;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Math;

public class VehicleDeployerBlockEntity extends BlockEntity implements MenuProvider {
   public CompoundTag entityData = new CompoundTag();
   public int spawnIntervalSeconds = 5;
   public boolean autoSpawnEnabled = true;
   public int idleClearTimeoutSeconds = 300;
   private int tickCounter = 0;
   @Nullable
   private UUID spawnedVehicleUUID = null;
   private boolean vehicleWasOccupied = false;
   private long lastOccupiedGameTime = 0L;
   private boolean idleClearTriggered = false;
   private final ContainerData dataAccess = new ContainerData() {
      public int get(int index) {
         return switch (index) {
            case 0 -> VehicleDeployerBlockEntity.this.spawnIntervalSeconds;
            case 1 -> VehicleDeployerBlockEntity.this.autoSpawnEnabled ? 1 : 0;
            case 2 -> VehicleDeployerBlockEntity.this.idleClearTimeoutSeconds;
            default -> 0;
         };
      }

      public void set(int index, int value) {
         switch (index) {
            case 0:
               VehicleDeployerBlockEntity.this.spawnIntervalSeconds = value;
               break;
            case 1:
               VehicleDeployerBlockEntity.this.autoSpawnEnabled = value != 0;
               break;
            case 2:
               VehicleDeployerBlockEntity.this.idleClearTimeoutSeconds = value;
         }

         VehicleDeployerBlockEntity.this.setChanged();
      }

      public int getCount() {
         return 3;
      }
   };

   public VehicleDeployerBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)DragonVehicleDeployer.VEHICLE_DEPLOYER_BLOCK_ENTITY.get(), pos, state);

      try {
         this.spawnIntervalSeconds = (Integer)Config.DEFAULT_SPAWN_INTERVAL.get();
         this.idleClearTimeoutSeconds = (Integer)Config.IDLE_CLEAR_TIMEOUT_SECONDS.get();
      } catch (IllegalStateException var4) {
      }
   }

   public void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.entityData = new CompoundTag();
      if (tag.contains("EntityType")) {
         this.entityData.putString("EntityType", tag.getString("EntityType"));
      }

      if (tag.contains("Entity")) {
         this.entityData.put("Entity", tag.getCompound("Entity"));
      }

      this.spawnIntervalSeconds = tag.contains("SpawnIntervalSeconds") ? tag.getInt("SpawnIntervalSeconds") : (Integer)Config.DEFAULT_SPAWN_INTERVAL.get();
      this.autoSpawnEnabled = tag.contains("AutoSpawnEnabled") ? tag.getBoolean("AutoSpawnEnabled") : true;
      this.idleClearTimeoutSeconds = tag.contains("IdleClearTimeoutSeconds")
         ? tag.getInt("IdleClearTimeoutSeconds")
         : (Integer)Config.IDLE_CLEAR_TIMEOUT_SECONDS.get();
      if (tag.hasUUID("SpawnedVehicleUUID")) {
         this.spawnedVehicleUUID = tag.getUUID("SpawnedVehicleUUID");
      } else {
         this.spawnedVehicleUUID = null;
      }

      this.vehicleWasOccupied = tag.getBoolean("VehicleWasOccupied");
      this.lastOccupiedGameTime = tag.getLong("LastOccupiedGameTime");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      if (this.entityData.contains("EntityType")) {
         tag.putString("EntityType", this.entityData.getString("EntityType"));
      }

      if (this.entityData.contains("Entity")) {
         tag.put("Entity", this.entityData.getCompound("Entity"));
      }

      tag.putInt("SpawnIntervalSeconds", this.spawnIntervalSeconds);
      tag.putBoolean("AutoSpawnEnabled", this.autoSpawnEnabled);
      tag.putInt("IdleClearTimeoutSeconds", this.idleClearTimeoutSeconds);
      if (this.spawnedVehicleUUID != null) {
         tag.putUUID("SpawnedVehicleUUID", this.spawnedVehicleUUID);
      }

      tag.putBoolean("VehicleWasOccupied", this.vehicleWasOccupied);
      tag.putLong("LastOccupiedGameTime", this.lastOccupiedGameTime);
   }

   @Nullable
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = new CompoundTag();
      this.saveAdditional(tag, registries);
      return tag;
   }

   public void writeEntityInfo(ItemStack stack) {
      CustomData customData = (CustomData)stack.get(DataComponents.BLOCK_ENTITY_DATA);
      if (customData != null) {
         this.entityData = customData.copyTag();
         this.spawnedVehicleUUID = null;
         this.vehicleWasOccupied = false;
         this.lastOccupiedGameTime = 0L;
         this.idleClearTriggered = false;
         this.setChanged();
      }
   }

   public void deploy(BlockState state) {
      if (this.level != null) {
         if (this.entityData.contains("EntityType")) {
            EntityType<?> entityType = (EntityType<?>)EntityType.byString(this.entityData.getString("EntityType")).orElse(null);
            if (entityType == null) {
               return;
            }

            Entity entity = entityType.create(this.level);
            if (entity == null) {
               return;
            }

            if (this.entityData.contains("Entity")) {
               CompoundTag entityTag = this.entityData.getCompound("Entity").copy();
               entityTag.remove("UUID");
               entity.load(entityTag);
            }

            Direction direction = (Direction)state.getValue(VehicleDeployerBlock.FACING);
            UUID newUUID = UUID.randomUUID();
            entity.setUUID(newUUID);
            entity.setPos(
               this.getBlockPos().getX() + 0.5 + (2.0 * Math.random() - 1.0) * 0.1F,
               this.getBlockPos().getY() + 1.5 + (2.0 * Math.random() - 1.0) * 0.1F,
               this.getBlockPos().getZ() + 0.5 + (2.0 * Math.random() - 1.0) * 0.1F
            );
            entity.setYRot(direction.toYRot());
            this.level.addFreshEntity(entity);
            this.spawnedVehicleUUID = newUUID;
            this.setChanged();
         }
      }
   }

   private boolean isSpawnedVehicleAlive() {
      if (this.level instanceof ServerLevel serverLevel) {
         if (this.spawnedVehicleUUID == null) {
            return false;
         } else {
            Entity entity = serverLevel.getEntity(this.spawnedVehicleUUID);
            return entity != null && entity.isAlive();
         }
      } else {
         return false;
      }
   }

   private void trackOccupancy(Level world) {
      int timeout = this.idleClearTimeoutSeconds;
      if (timeout > 0) {
         if (world instanceof ServerLevel serverLevel) {
            if (this.spawnedVehicleUUID == null) {
               this.vehicleWasOccupied = false;
               this.lastOccupiedGameTime = 0L;
            } else {
               Entity entity = serverLevel.getEntity(this.spawnedVehicleUUID);
               if (entity != null && entity.isAlive()) {
                  boolean hasPassengers = !entity.getPassengers().isEmpty();
                  if (hasPassengers) {
                     this.vehicleWasOccupied = true;
                     this.lastOccupiedGameTime = world.getGameTime();
                  } else if (this.vehicleWasOccupied) {
                     long idleTicks = world.getGameTime() - this.lastOccupiedGameTime;
                     if (idleTicks >= timeout * 20L) {
                        entity.discard();
                        this.spawnedVehicleUUID = null;
                        this.vehicleWasOccupied = false;
                        this.lastOccupiedGameTime = 0L;
                        this.idleClearTriggered = true;
                        this.tickCounter = 0;
                        this.setChanged();
                     }
                  }
               } else {
                  this.vehicleWasOccupied = false;
                  this.lastOccupiedGameTime = 0L;
                  this.spawnedVehicleUUID = null;
               }
            }
         }
      }
   }

   public static void tick(Level world, BlockPos pos, BlockState state, VehicleDeployerBlockEntity blockEntity) {
      if (!world.isClientSide) {
         if (blockEntity.autoSpawnEnabled) {
            if (blockEntity.entityData.contains("EntityType")) {
               blockEntity.trackOccupancy(world);
               if (blockEntity.idleClearTriggered) {
                  blockEntity.idleClearTriggered = false;
                  blockEntity.deploy(state);
               } else {
                  blockEntity.tickCounter++;
                  if (blockEntity.tickCounter >= blockEntity.spawnIntervalSeconds * 20) {
                     blockEntity.tickCounter = 0;
                     if (!blockEntity.isSpawnedVehicleAlive()) {
                        blockEntity.deploy(state);
                     }
                  }
               }
            }
         }
      }
   }

   public Component getDisplayName() {
      return Component.translatable("container.dragonrise_reforge.deployer_config");
   }

   @Nullable
   public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      return new DeployerConfigMenu(containerId, playerInventory, this.getBlockPos(), this.dataAccess);
   }
}
