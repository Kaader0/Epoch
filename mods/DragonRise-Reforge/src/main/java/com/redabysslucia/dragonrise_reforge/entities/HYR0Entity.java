package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.client.animation.HYR0Animations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class HYR0Entity extends VehicleEntity {
   public static final EntityDataAccessor<Boolean> IS_TREE = SynchedEntityData.defineId(HYR0Entity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> TREE_COOLDOWN = SynchedEntityData.defineId(HYR0Entity.class, EntityDataSerializers.INT);
   public static final int TREE_COOLDOWN_TICKS = 80;
   private static final double STILL_SPEED = 0.02;
   private boolean lastDecoyInput = false;
   private boolean clientLastTree = false;
   private boolean clientCannonFiring = false;
   private boolean clientMainMgFiring = false;
   private boolean clientPassengerMgFiring = false;
   private boolean clientAnimInitialised = false;
   private final Float[][] PitchAdjustments = new Float[][]{{180.0F, 180.0F, 180.0F, 5.0F, -5.0F}, {-180.0F, -180.0F, 180.0F, 5.0F, -5.0F}};

   public HYR0Entity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(IS_TREE, false);
      builder.define(TREE_COOLDOWN, 0);
   }

   public boolean isTree() {
      return (Boolean)this.entityData.get(IS_TREE);
   }

   public int treeCooldown() {
      return (Integer)this.entityData.get(TREE_COOLDOWN);
   }

   public void setTree(boolean tree) {
      this.entityData.set(IS_TREE, tree);
      this.entityData.set(TREE_COOLDOWN, 80);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("IsTree", this.isTree());
      compound.putInt("TreeCooldown", this.treeCooldown());
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.entityData.set(IS_TREE, compound.getBoolean("IsTree"));
      this.entityData.set(TREE_COOLDOWN, compound.getInt("TreeCooldown"));
   }

   private boolean isStill() {
      Vec3 motion = this.getDeltaMovement();
      return Math.abs(motion.x) < 0.02 && Math.abs(motion.z) < 0.02;
   }

   private boolean isAnyWeaponFiring() {
      for (GunData data : this.getGunDataMap().values()) {
         if (data != null && data.shootTimer.get() > 0) {
            return true;
         }
      }

      return false;
   }

   public void baseTick() {
      super.baseTick();
      int cooldown = this.treeCooldown();
      if (cooldown > 0) {
         this.entityData.set(TREE_COOLDOWN, cooldown - 1);
      }

      if (!this.level().isClientSide) {
         this.serverTreeTick();
      } else {
         this.clientAnimationTick();
      }
   }

   private void serverTreeTick() {
      boolean input = this.decoyInputDown();
      boolean pressed = input && !this.lastDecoyInput;
      this.lastDecoyInput = input;
      boolean still = this.isStill();
      if (this.isTree()) {
         if (this.isAnyWeaponFiring()) {
            this.setTree(false);
            this.sendMessage("§c开火暴露：幻影伪装已解除");
            return;
         }

         if (!still) {
            this.setTree(false);
            return;
         }
      }

      if (pressed) {
         if (this.treeCooldown() > 0) {
            this.sendMessage("§c变树系统冷却中（" + (this.treeCooldown() / 20 + 1) + " 秒）");
         } else if (!still) {
            this.sendMessage("§c行进中无法变树（请先停车）");
         } else {
            boolean toTree = !this.isTree();
            this.setTree(toTree);
            this.sendMessage(toTree ? "§a幻影伪装：已展开（再次按下干扰键变回）" : "§a幻影伪装：已收起");
         }
      }
   }

   private void clientAnimationTick() {
      boolean tree = this.isTree();
      if (!this.clientAnimInitialised) {
         this.clientAnimInitialised = true;
         this.clientLastTree = tree;
         HYR0Animations.suppressAutoIdle(this);
         if (tree) {
            HYR0Animations.playTurnToTree(this, true);
         }
      } else if (tree != this.clientLastTree) {
         this.clientLastTree = tree;
         HYR0Animations.playTurnToTree(this, tree);
      }

      boolean cannon = this.isWeaponFiring("Cannon");
      if (cannon != this.clientCannonFiring) {
         this.clientCannonFiring = cannon;
         if (cannon) {
            HYR0Animations.setFiring(this, "animation.cannon.fire", false, true);
         }
      }

      boolean mainMg = this.isWeaponFiring("MainMachineGun");
      if (mainMg != this.clientMainMgFiring) {
         this.clientMainMgFiring = mainMg;
         HYR0Animations.setFiring(this, "animation.main_machine_gun.idle", true, mainMg);
      }

      boolean passengerMg = this.isWeaponFiring("PassengerMachineGun");
      if (passengerMg != this.clientPassengerMgFiring) {
         this.clientPassengerMgFiring = passengerMg;
         HYR0Animations.setFiring(this, "animation.passenger_machine_gun.fire", true, passengerMg);
      }
   }

   private void sendMessage(String text) {
      if (this.getFirstPassenger() instanceof Player player) {
         player.displayClientMessage(Component.literal(text), true);
      }
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 100.0F;
   }

   public float getWheelMaxHealth() {
      return 100.0F;
   }

   public float getEngineMaxHealth() {
      return 150.0F;
   }
}
