package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext;
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Aircraft;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModTags.Items;
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.google.gson.JsonObject;
import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import com.redabysslucia.dragonrise_reforge.network.message.RemoteSeatSyncMessage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

public class ShuangweixieEntity extends DroneEntity {
   private static final float DRONE_ROLL_DAMP = 0.9F;
   private static final String GEAR_UP_ANIM = "animation.shuangweixie.gear_up";
   private static final String GEAR_DOWN_ANIM = "animation.shuangweixie.gear_down";
   private boolean dr$wasGearUp;
   public static final String DR_REMOTE_SEAT = "DrRemoteSeat";

   public ShuangweixieEntity(EntityType<? extends DroneEntity> type, Level world) {
      super(type, world);
   }

   public boolean shouldSendHitSounds() {
      return true;
   }

   public void travel() {
      Aircraft aircraft = this.getEngineInfo() instanceof Aircraft ac ? ac : this.dr$aircraftConfig();
      this.setEngineInfo(aircraft);
      VehicleEngineUtils.aircraftEngine(this, aircraft);
   }

   public void baseTick() {
      super.baseTick();
      this.dr$tickGearAnimation();
      this.setZRot(this.getRoll() / 0.9F);
      if (this.onGround()) {
         this.setXRot(this.getXRot() * 0.75F);
         this.setZRot(this.getRoll() * 0.75F);
      }
   }

   private void dr$tickGearAnimation() {
      if (this.level().isClientSide()) {
         VehicleAnimationInstance<VehicleEntity> ani = this.getAnimationInstance();
         if (ani != null) {
            VehicleAnimationContext<VehicleEntity> ctx = ani.getContext();
            boolean gearUp = this.getGearUp() && this.getSynchedGearRot() > 0.0F && this.getSynchedGearRot() < 1.0F || this.getSynchedGearRot() == 1.0F;
            boolean gearDown = !this.getGearUp() && this.getSynchedGearRot() > 0.0F && this.getSynchedGearRot() < 1.0F || this.getSynchedGearRot() == 0.0F;
            if (gearUp && !this.dr$wasGearUp) {
               ctx.stopAnimation("animation.shuangweixie.gear_down", 0);
               ctx.playAnimation("animation.shuangweixie.gear_up", AnimationPlayType.PLAY_ONCE_HOLD, 0);
            } else if (gearDown && this.dr$wasGearUp) {
               ctx.stopAnimation("animation.shuangweixie.gear_up", 0);
               ctx.playAnimation("animation.shuangweixie.gear_down", AnimationPlayType.PLAY_ONCE_HOLD, 0);
            }

            this.dr$wasGearUp = gearUp;
         }
      }
   }

   private Aircraft dr$aircraftConfig() {
      JsonObject cfg = this.computed().getEngineInfo();
      Aircraft ac = new Aircraft();
      ac.setIncrement(dr$float(cfg, "Increment", 1.2F));
      ac.setDecrement(dr$float(cfg, "Decrement", 1.0F));
      ac.setPitchSpeed(dr$float(cfg, "PitchSpeed", 1.0F));
      ac.setYawSpeed(dr$float(cfg, "YawSpeed", 1.0F));
      ac.setRollSpeed(dr$float(cfg, "RollSpeed", 1.0F));
      ac.setLiftSpeed(dr$float(cfg, "LiftSpeed", 1.25F));
      ac.setSpeed(dr$float(cfg, "Speed", 1.0F));
      ac.setClampPitch(dr$float(cfg, "ClampPitch", 60.0F));
      ac.setClampRoll(dr$float(cfg, "ClampRoll", 60.0F));
      ac.setSpeedRate(dr$float(cfg, "SpeedRate", 1.0F));
      ac.setGearRotateAngle(dr$float(cfg, "GearRotateAngle", 85.0F));
      ac.setHasGear(dr$bool(cfg, "HasGear", false));
      ac.setHasStukaSound(dr$bool(cfg, "HasStukaSound", false));
      ac.setResistance(dr$float(cfg, "Resistance", 1.0F));
      ac.setEnergyCostRate(dr$double(cfg, "EnergyCostRate", 256.0));
      ac.setEngineSoundVolume(dr$float(cfg, "EngineSoundVolume", 0.9F));
      ac.setEngineStartSound(SoundEvents.EMPTY);
      return ac;
   }

   private static float dr$float(JsonObject cfg, String key, float fallback) {
      if (cfg != null && cfg.has(key)) {
         try {
            return cfg.get(key).getAsFloat();
         } catch (Exception var4) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   private static boolean dr$bool(JsonObject cfg, String key, boolean fallback) {
      if (cfg != null && cfg.has(key)) {
         try {
            return cfg.get(key).getAsBoolean();
         } catch (Exception var4) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   private static double dr$double(JsonObject cfg, String key, double fallback) {
      if (cfg != null && cfg.has(key)) {
         try {
            return cfg.get(key).getAsDouble();
         } catch (Exception var5) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   public int getSeatIndex(Entity entity) {
      int real = super.getSeatIndex(entity);
      if (real >= 0) {
         return real;
      } else {
         return entity instanceof Player player ? this.dr$remoteSeat(player) : real;
      }
   }

   public List<Entity> getOrderedPassengers() {
      List<Entity> out = new ArrayList<>(super.getOrderedPassengers());
      if (this.level() == null) {
         return out;
      } else {
         for (Player other : this.level().players()) {
            int seat = this.dr$remoteSeat(other);
            if (seat >= 0 && seat < out.size() && out.get(seat) == null) {
               out.set(seat, other);
            }
         }

         return out;
      }
   }

   private int dr$seatCount() {
      return Math.max(1, this.getMaxPassengers());
   }

   private boolean dr$isRemoteController(Player player) {
      return this.dr$remoteSeat(player) >= 0;
   }

   public int dr$remoteSeat(Player player) {
      if (player == null) {
         return -1;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (!stack.is((Item)ModItems.MONITOR.get())) {
            return -1;
         } else {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag == null) {
               return -1;
            } else if (tag.getBoolean("Using") && tag.getBoolean("Linked") && this.getStringUUID().equals(tag.getString("LinkedDrone"))) {
               int seat = tag.contains("DrRemoteSeat") ? tag.getInt("DrRemoteSeat") : 0;
               return Mth.clamp(seat, 0, this.dr$seatCount() - 1);
            } else {
               return -1;
            }
         }
      }
   }

   private boolean dr$seatTakenByOther(Player player, int seat) {
      for (Player other : this.level().players()) {
         if (other != player && this.dr$remoteSeat(other) == seat) {
            return true;
         }
      }

      return false;
   }

   private void dr$assignSeatOnBind(Player player, ItemStack stack) {
      CompoundTag tag = NBTTool.getTag(stack);
      boolean alreadyOurs = this.getStringUUID().equals(tag.getString("LinkedDrone"));
      if (!alreadyOurs || !tag.contains("DrRemoteSeat")) {
         int assigned = 0;

         for (int i = 0; i < this.dr$seatCount(); i++) {
            if (!this.dr$seatTakenByOther(player, i)) {
               assigned = i;
               break;
            }
         }

         if (assigned != tag.getInt("DrRemoteSeat")) {
            tag.putInt("DrRemoteSeat", assigned);
            NBTTool.saveTag(stack, tag);
         }
      }
   }

   public int dr$switchRemoteSeat(Player player, int index) {
      int current = this.dr$remoteSeat(player);
      if (current < 0) {
         return current;
      } else if (index < 0 || index >= this.dr$seatCount() || index == current) {
         return current;
      } else if (this.dr$seatTakenByOther(player, index)) {
         player.displayClientMessage(Component.translatable("message.dragonrise_reforge.seat_taken", new Object[]{index + 1}), true);
         return current;
      } else {
         ItemStack held = player.getMainHandItem();
         CompoundTag seatTag = NBTTool.getTag(held);
         seatTag.putInt("DrRemoteSeat", index);
         NBTTool.saveTag(held, seatTag);
         player.displayClientMessage(Component.translatable("message.dragonrise_reforge.seat_switched", new Object[]{index + 1}), true);
         return index;
      }
   }

   private boolean dr$canAcceptController(Player player, ItemStack stack) {
      CompoundTag tag = NBTTool.getTag(stack);
      if (this.getStringUUID().equals(tag.getString("LinkedDrone"))) {
         return true;
      } else {
         int active = 0;

         for (Player other : this.level().players()) {
            if (other != player && this.dr$isRemoteController(other)) {
               active++;
            }
         }

         return active < this.dr$seatCount();
      }
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (stack.is((Item)ModItems.MONITOR.get())) {
         if (!this.level().isClientSide()) {
            if (!this.dr$canAcceptController(player, stack)) {
               player.displayClientMessage(Component.translatable("message.dragonrise_reforge.remote_slots_full", new Object[]{this.dr$seatCount()}), true);
               return InteractionResult.FAIL;
            }

            this.dr$assignSeatOnBind(player, stack);
            if (player instanceof ServerPlayer sp) {
               int seat = NBTTool.getTag(stack).contains("DrRemoteSeat") ? NBTTool.getTag(stack).getInt("DrRemoteSeat") : 0;
               PacketDistributor.sendToPlayer(sp, new RemoteSeatSyncMessage(seat), new CustomPacketPayload[0]);
            }
         }

         return super.interact(player, hand);
      } else if (player.isShiftKeyDown() && stack.is(Items.TOOLS_CROWBAR)) {
         if (!this.level().isClientSide()) {
            Dragonrise_reforge.LOGGER.info("[DR-CONTAINER] 撬棍回收 {}", this.getStringUUID());
            this.dr$recycle(player);
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide());
      } else if (player.isShiftKeyDown() && stack.isEmpty() && this.hasMenu() && this.getContainerSize() > 0) {
         if (!this.level().isClientSide()) {
            Dragonrise_reforge.LOGGER
               .info(
                  "[DR-CONTAINER] 打开弹药容器 {} (size={}, type={})",
                  new Object[]{this.getStringUUID(), this.getContainerSize(), this.computed().getVehicleContainerType()}
               );
            this.openMenu(player);
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide());
      } else {
         return InteractionResult.PASS;
      }
   }

   private void dr$recycle(Player player) {
      player.getInventory().items.stream().filter(s -> s.is((Item)ModItems.MONITOR.get())).forEach(s -> {
         CompoundTag linkTag = NBTTool.getTag(s);
         if (linkTag.getString("LinkedDrone").equals(this.getStringUUID())) {
            MonitorItem.disLink(linkTag, player);
            NBTTool.saveTag(s, linkTag);
         }
      });
      ItemHandlerHelper.giveItemToPlayer(player, ContainerBlockItem.createInstance((EntityType)ModEntities.SHUANGWEIXIE.get()));
      this.discard();
   }

   public ItemStack getPickResult() {
      return ContainerBlockItem.createInstance((EntityType)ModEntities.SHUANGWEIXIE.get());
   }
}
