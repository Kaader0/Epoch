package com.redabysslucia.dragonrise_reforge.entities.special;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.init.ModSounds;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.registries.DeferredHolder;

public class R6DroneEntity extends Entity {
   public static final double BASE_SPEED = 0.28;
   public static final double SPRINT_MULTIPLIER = 1.3;
   public static final double GRAVITY = 0.08;
   public static final double ACCEL_GROUND = 0.6;
   public static final double ACCEL_AIR = 0.05;
   public static final double JUMP_SPEED = 0.62;
   public static final double JUMP_MIN_VY = 0.25;
   public static final double JUMP_HORIZONTAL_SPEED = 0.6;
   public static final int JUMP_COOLDOWN = 40;
   private static final EntityDataAccessor<Optional<UUID>> CONTROLLER = SynchedEntityData.defineId(R6DroneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
   private boolean forward;
   private boolean back;
   private boolean left;
   private boolean right;
   private boolean sprint;
   private boolean jump;
   private float health = 5.0F;
   private int jumpCooldown;
   private boolean wasOnGround;
   private double prevPrevX;
   private double prevPrevY;
   private double prevPrevZ;
   private double prevX;
   private double prevY;
   private double prevZ;
   private double smoothX;
   private double smoothY;
   private double smoothZ;
   private boolean smoothInit;
   private static final double MAX_SPLINE_STEP = 0.9;
   private static final double SMOOTH_ALPHA = 0.25;

   private void playDroneSound(DeferredHolder<SoundEvent, SoundEvent> sound, float volume) {
      if (!this.level().isClientSide()) {
         Player controller = this.getController();
         if (controller instanceof ServerPlayer sp && this.isMonitorControlling(controller)) {
            sp.connection
               .send(
                  new ClientboundSoundPacket(
                     Holder.direct((SoundEvent)sound.get()),
                     SoundSource.PLAYERS,
                     this.getX(),
                     this.getY(),
                     this.getZ(),
                     volume,
                     1.0F,
                     this.level().getRandom().nextLong()
                  )
               );
         } else {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)sound.get(), SoundSource.PLAYERS, volume, 1.0F);
         }
      }
   }

   protected void playDroneSound(SoundEvent sound, float volume) {
      if (!this.level().isClientSide()) {
         Player controller = this.getController();
         if (controller instanceof ServerPlayer sp && this.isMonitorControlling(controller)) {
            sp.connection
               .send(
                  new ClientboundSoundPacket(
                     Holder.direct(sound), SoundSource.PLAYERS, this.getX(), this.getY(), this.getZ(), volume, 1.0F, this.level().getRandom().nextLong()
                  )
               );
         } else {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.PLAYERS, volume, 1.0F);
         }
      }
   }

   public R6DroneEntity(EntityType<? extends R6DroneEntity> type, Level level) {
      super(type, level);
   }

   public float maxUpStep() {
      return 0.6F;
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(CONTROLLER, Optional.empty());
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.prevPrevX = this.prevX;
         this.prevPrevY = this.prevY;
         this.prevPrevZ = this.prevZ;
         this.prevX = this.getX();
         this.prevY = this.getY();
         this.prevZ = this.getZ();
      } else {
         Player controller = this.getController();
         boolean monitoring = controller != null && this.isMonitorControlling(controller);
         if (monitoring) {
            this.setYRot(controller.getYRot());
            this.setXRot(Mth.clamp(controller.getXRot(), -90.0F, 90.0F));
         } else {
            this.forward = this.back = this.left = this.right = this.sprint = this.jump = false;
         }

         if (!this.wasOnGround && this.onGround()) {
            this.playDroneSound(ModSounds.R6_DRONE_DOWN, 1.0F);
         }

         this.wasOnGround = this.onGround();
         if (this.jumpCooldown > 0) {
            this.jumpCooldown--;
         }

         Vec3 vel = this.getDeltaMovement();
         vel = vel.add(0.0, -0.08, 0.0);
         double fwd = (this.forward ? 1.0 : 0.0) - (this.back ? 1.0 : 0.0);
         double strafe = (this.right ? 1.0 : 0.0) - (this.left ? 1.0 : 0.0);
         double yaw = Math.toRadians(this.getYRot());
         Vec3 forwardVec = new Vec3(-Mth.sin((float)yaw), 0.0, Mth.cos((float)yaw));
         Vec3 rightVec = new Vec3(-forwardVec.z, 0.0, forwardVec.x);
         Vec3 wish = forwardVec.scale(fwd).add(rightVec.scale(strafe));
         if (wish.lengthSqr() > 1.0E-6) {
            wish = wish.normalize();
         }

         double speed = 0.28 * (this.sprint ? 1.3 : 1.0);
         Vec3 target = wish.scale(speed);
         Vec3 horiz = new Vec3(vel.x, 0.0, vel.z);
         Vec3 newHoriz = horiz.lerp(target, this.onGround() ? 0.6 : 0.05);
         vel = new Vec3(newHoriz.x, vel.y, newHoriz.z);
         if (this.jumpCooldown <= 0 && this.onGround() && this.jump) {
            Vec3 look = this.getLookAngle();
            double vx = look.x * 0.6;
            double vy = look.y * 0.62 + 0.25;
            double vz = look.z * 0.6;
            vel = new Vec3(vx, vy, vz);
            this.jumpCooldown = 40;
            this.playDroneSound(ModSounds.R6_DRONE_JUMP, 1.0F);
         }

         this.setDeltaMovement(vel);
         this.move(MoverType.SELF, vel);
      }
   }

   public void processInput(short keys) {
      this.left = (keys & 1) > 0;
      this.right = (keys & 2) > 0;
      this.forward = (keys & 4) > 0;
      this.back = (keys & 8) > 0;
      this.jump = (keys & 16) > 0;
      this.sprint = (keys & 256) > 0;
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (stack.is((Item)ModItems.MONITOR.get())) {
         if (!player.isShiftKeyDown()) {
            if (this.getController() == null) {
               this.entityData.set(CONTROLLER, Optional.of(player.getUUID()));
               CompoundTag tag = NBTTool.getTag(stack);
               MonitorItem.link(tag, this.getStringUUID());
               NBTTool.saveTag(stack, tag);
               player.displayClientMessage(Component.translatable("tips.superbwarfare.monitor.linked").withStyle(ChatFormatting.GREEN), true);
               if (!this.level().isClientSide()) {
                  player.level().playSound(null, player.blockPosition(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.5F, 1.0F);
               }
            } else {
               player.displayClientMessage(Component.translatable("tips.superbwarfare.drone.already_linked").withStyle(ChatFormatting.RED), true);
            }
         } else {
            this.recycle(player);
         }
      } else if (player.isShiftKeyDown()) {
         this.recycle(player);
      }

      return InteractionResult.sidedSuccess(this.level().isClientSide());
   }

   private void recycle(Player player) {
      if (!this.level().isClientSide()) {
         Player controller = this.getController();
         if (controller != null) {
            ItemStack ctrlStack = controller.getMainHandItem();
            if (ctrlStack.is((Item)ModItems.MONITOR.get())) {
               String linked = NBTTool.getTag(ctrlStack).getString("LinkedDrone");
               if (linked.equals(this.getStringUUID())) {
                  CompoundTag tag = NBTTool.getTag(ctrlStack);
                  MonitorItem.disLink(tag, controller);
                  NBTTool.saveTag(ctrlStack, tag);
               }
            }
         }

         ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(this.getDeployItem()));
         player.displayClientMessage(Component.translatable("tips.superbwarfare.drone.unlinked").withStyle(ChatFormatting.GREEN), true);
         this.discard();
      }
   }

   protected Item getDeployItem() {
      return (Item)com.redabysslucia.dragonrise_reforge.init.ModItems.R6_DRONE.get();
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide() && !this.isRemoved()) {
         this.health -= amount;
         if (this.health <= 0.0F) {
            this.destroy();
         }

         return true;
      } else {
         return false;
      }
   }

   private void destroy() {
      if (!this.level().isClientSide() && !this.isRemoved()) {
         Player controller = this.getController();
         if (controller != null) {
            ItemStack stack = controller.getMainHandItem();
            if (stack.is((Item)ModItems.MONITOR.get())) {
               String linked = NBTTool.getTag(stack).getString("LinkedDrone");
               if (linked.equals(this.getStringUUID())) {
                  CompoundTag tag = NBTTool.getTag(stack);
                  MonitorItem.disLink(tag, controller);
                  NBTTool.saveTag(stack, tag);
               }
            }
         }

         this.discard();
         this.level().explode(null, this.getX(), this.getY(), this.getZ(), 0.8F, ExplosionInteraction.NONE);
      }
   }

   public float getRenderYaw(float partialTick) {
      return Mth.lerp(partialTick, this.yRotO, this.getYRot());
   }

   public float getRenderPitch(float partialTick) {
      return Mth.lerp(partialTick, this.xRotO, this.getXRot());
   }

   public void resetSmoothState() {
      this.smoothInit = false;
   }

   public static R6DroneEntity findServerDrone(ServerLevel level, String uuidString) {
      if (uuidString != null && uuidString.length() == 36) {
         UUID uuid;
         try {
            uuid = UUID.fromString(uuidString);
         } catch (IllegalArgumentException var5) {
            return null;
         }

         Entity e = (Entity)level.getEntities().get(uuid);
         return e instanceof R6DroneEntity drone ? drone : null;
      } else {
         return null;
      }
   }

   public Player getController() {
      UUID uuid = (UUID)((Optional)this.entityData.get(CONTROLLER)).orElse(null);
      return uuid == null ? null : this.level().getPlayerByUUID(uuid);
   }

   public boolean isMonitorControlling(Player player) {
      ItemStack stack = player.getMainHandItem();
      return stack.is((Item)ModItems.MONITOR.get()) && NBTTool.getTag(stack).getBoolean("Using") && NBTTool.getTag(stack).getBoolean("Linked");
   }

   public Vec3 getRenderPosition(float partialTick) {
      if (!this.level().isClientSide()) {
         return this.position();
      } else {
         double cx = this.getX();
         double cy = this.getY();
         double cz = this.getZ();
         double dx = cx - this.prevX;
         double dy = cy - this.prevY;
         double dz = cz - this.prevZ;
         double stepSqr = dx * dx + dy * dy + dz * dz;
         return stepSqr > 0.81
            ? new Vec3(Mth.lerp(partialTick, this.xOld, cx), Mth.lerp(partialTick, this.yOld, cy), Mth.lerp(partialTick, this.zOld, cz))
            : new Vec3(
               catmullRom(partialTick, this.prevPrevX, this.prevX, cx),
               catmullRom(partialTick, this.prevPrevY, this.prevY, cy),
               catmullRom(partialTick, this.prevPrevZ, this.prevZ, cz)
            );
      }
   }

   private static double catmullRom(float t, double p0, double p1, double p2) {
      double p3 = p2 + (p2 - p1);
      double t2 = t * t;
      double t3 = t2 * t;
      return 0.5 * (2.0 * p1 + (-p0 + p2) * t + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t2 + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * t3);
   }

   public Vec3 advanceSmoothPosition(float partialTick) {
      Vec3 target = this.getRenderPosition(partialTick);
      if (!this.smoothInit) {
         this.smoothX = target.x;
         this.smoothY = target.y;
         this.smoothZ = target.z;
         this.smoothInit = true;
         return target;
      } else {
         double cx = this.getX();
         double cy = this.getY();
         double cz = this.getZ();
         double dx = cx - this.prevX;
         double dy = cy - this.prevY;
         double dz = cz - this.prevZ;
         boolean transientStep = dx * dx + dy * dy + dz * dz > 0.81;
         if (transientStep) {
            this.smoothX = target.x;
            this.smoothY = target.y;
            this.smoothZ = target.z;
            return target;
         } else {
            this.smoothX = this.smoothX + (target.x - this.smoothX) * 0.25;
            this.smoothY = this.smoothY + (target.y - this.smoothY) * 0.25;
            this.smoothZ = this.smoothZ + (target.z - this.smoothZ) * 0.25;
            return new Vec3(this.smoothX, this.smoothY, this.smoothZ);
         }
      }
   }

   public Vec3 getSmoothPositionOrNull() {
      return !this.smoothInit ? null : new Vec3(this.smoothX, this.smoothY, this.smoothZ);
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("Health", this.health);
      UUID uuid = (UUID)((Optional)this.entityData.get(CONTROLLER)).orElse(null);
      if (uuid != null) {
         tag.putUUID("Controller", uuid);
      }
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      if (tag.contains("Health")) {
         this.health = tag.getFloat("Health");
      }

      if (tag.hasUUID("Controller")) {
         this.entityData.set(CONTROLLER, Optional.of(tag.getUUID("Controller")));
      }
   }
}
