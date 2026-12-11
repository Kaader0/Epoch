package com.redabysslucia.dragonrise_reforge.entities.special;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.HandGrenadeEntity;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import com.redabysslucia.dragonrise_reforge.init.ModItems;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class ClusterChargeEntity extends HangingEntity implements OwnableEntity {
   public static final int PLACE_SOUND_DELAY_TICKS = 16;
   public static final int ARMING_SOUND_TICKS = 60;
   public static final int FIRING_START_TICK = 76;
   public static final int SHOT_COUNT = 5;
   public static final int SHOT_INTERVAL_TICKS = 10;
   public static final float GRENADE_VELOCITY = 0.87F;
   public static final int GRENADE_FUSE_TICKS = 40;
   public static final float FAN_ANGLE_DEGREES = 60.0F;
   public static final double CONE_RADIUS = 5.0;
   private static final SoundEvent FIRE_SOUND = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("superbwarfare", "m_79_fire_1p"));
   private static final SoundEvent ARMING_SOUND = SoundEvent.createVariableRangeEvent(
      ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "cluster_charge_starting")
   );
   private int corner;
   private int shotsFired;
   private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(
      ClusterChargeEntity.class, EntityDataSerializers.OPTIONAL_UUID
   );

   public ClusterChargeEntity(EntityType<? extends ClusterChargeEntity> type, Level level) {
      super(type, level);
   }

   public ClusterChargeEntity(EntityType<? extends ClusterChargeEntity> type, LivingEntity owner, Level level) {
      super(type, level);
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID());
      }
   }

   public ClusterChargeEntity(EntityType<? extends ClusterChargeEntity> type, LivingEntity owner, Level level, BlockPos pos, Direction direction, int corner) {
      super(type, level, pos);
      this.corner = corner;
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID());
      }

      this.setDirection(direction);
   }

   public ClusterChargeEntity(Level level) {
      this((EntityType<? extends ClusterChargeEntity>)ModEntities.CLUSTER_CHARGE.get(), level);
   }

   public ClusterChargeEntity(LivingEntity owner, Level level) {
      this((EntityType<? extends ClusterChargeEntity>)ModEntities.CLUSTER_CHARGE.get(), owner, level);
   }

   public ClusterChargeEntity(LivingEntity owner, Level level, BlockPos pos, Direction direction, int corner) {
      this((EntityType<? extends ClusterChargeEntity>)ModEntities.CLUSTER_CHARGE.get(), owner, level, pos, direction, corner);
   }

   public boolean hurt(DamageSource source, float amount) {
      return source.getDirectEntity() instanceof ClusterChargeEntity ? false : super.hurt(source, amount);
   }

   protected void defineSynchedData(Builder builder) {
      builder.define(OWNER_UUID, Optional.empty());
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Corner", this.corner);
      tag.putInt("ShotsFired", this.shotsFired);
      if (this.getOwnerUUID() != null) {
         tag.putUUID("Owner", this.getOwnerUUID());
      }

      tag.putByte("Facing", (byte)this.direction.get3DDataValue());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.contains("Corner")) {
         this.corner = tag.getInt("Corner");
      }

      if (tag.contains("ShotsFired")) {
         this.shotsFired = tag.getInt("ShotsFired");
      }

      UUID uuid = null;
      if (tag.hasUUID("Owner")) {
         uuid = tag.getUUID("Owner");
      } else if (tag.contains("Owner")) {
         try {
            uuid = UUID.fromString(tag.getString("Owner"));
         } catch (Exception var5) {
         }
      }

      if (uuid != null) {
         try {
            this.setOwnerUUID(uuid);
         } catch (Throwable var4) {
         }
      }

      if (tag.contains("Facing")) {
         this.setDirection(Direction.from3DDataValue(tag.getByte("Facing")));
      }
   }

   protected void setDirection(Direction direction) {
      this.direction = direction;
      if (direction.getAxis().isHorizontal()) {
         this.setXRot(0.0F);
         this.setYRot(direction.get2DDataValue() * 90);
      } else {
         this.setXRot(-90 * direction.getAxisDirection().getStep());
         this.setYRot(0.0F);
      }

      this.xRotO = this.getXRot();
      this.yRotO = this.getYRot();
      this.recalculateBoundingBox();
   }

   protected AABB calculateBoundingBox(BlockPos pos, Direction direction) {
      if (direction == null) {
         return new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
      } else {
         double d0 = 0.46875;
         double centerX = pos.getX() + 0.5 - direction.getStepX() * d0;
         double centerY = pos.getY() + 0.5 - direction.getStepY() * d0;
         double centerZ = pos.getZ() + 0.5 - direction.getStepZ() * d0;
         double halfWidth = this.getWidth() / 32.0;
         double halfHeight = this.getHeight() / 32.0;
         Vec3 cornerOffset = this.calculateCornerOffset(direction, this.corner, halfWidth, halfHeight);
         double finalX = centerX + cornerOffset.x;
         double finalY = centerY + cornerOffset.y;
         double finalZ = centerZ + cornerOffset.z;
         double dx = this.getWidth() / 32.0;
         double dy = this.getHeight() / 32.0;
         double dz = this.getWidth() / 32.0;
         switch (direction.getAxis()) {
            case X:
               dx = 0.03125;
               break;
            case Y:
               dy = 0.03125;
               break;
            case Z:
               dz = 0.03125;
         }

         return new AABB(finalX - dx, finalY - dy, finalZ - dz, finalX + dx, finalY + dy, finalZ + dz);
      }
   }

   private Vec3 calculateCornerOffset(Direction direction, int corner, double width, double height) {
      if (corner >= 0 && corner <= 3) {
         boolean left = corner == 0 || corner == 1;
         boolean top = corner == 0 || corner == 3;
         double signY = top ? 1.0 : -1.0;

         return switch (direction) {
            case NORTH -> {
               double signX = left ? 1.0 : -1.0;
               yield new Vec3(signX * width, signY * height, 0.0);
            }
            case SOUTH -> {
               double signX = left ? -1.0 : 1.0;
               yield new Vec3(signX * width, signY * height, 0.0);
            }
            case WEST -> {
               double signZ = left ? -1.0 : 1.0;
               yield new Vec3(0.0, signY * height, signZ * width);
            }
            case EAST -> {
               double signZ = left ? 1.0 : -1.0;
               yield new Vec3(0.0, signY * height, signZ * width);
            }
            default -> Vec3.ZERO;
         };
      } else {
         return Vec3.ZERO;
      }
   }

   public int getWidth() {
      return 8;
   }

   public int getHeight() {
      return 8;
   }

   public void dropItem(Entity pBrokenEntity) {
   }

   public void playPlacementSound() {
      this.playSound(SoundEvents.ITEM_FRAME_PLACE, 1.0F, 1.0F);
   }

   public boolean survives() {
      if (!this.level().noCollision(this)) {
         return false;
      } else {
         BlockState blockstate = this.level().getBlockState(this.pos.relative(this.direction.getOpposite()));
         boolean wallOk = blockstate.isSolid() || this.direction.getAxis().isHorizontal() && DiodeBlock.isDiode(blockstate);
         return wallOk && this.level().getEntities(this, this.getBoundingBox(), HANGING_ENTITY).isEmpty();
      }
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
      int data = this.corner * 10 + this.direction.get3DDataValue();
      return new ClientboundAddEntityPacket(this, entity, data);
   }

   public void recreateFromPacket(ClientboundAddEntityPacket packet) {
      super.recreateFromPacket(packet);
      this.corner = packet.getData() / 10;
      this.setDirection(Direction.from3DDataValue(packet.getData() % 10));
   }

   public void setOwnerUUID(UUID pUuid) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(pUuid));
   }

   public UUID getOwnerUUID() {
      return (UUID)((Optional)this.entityData.get(OWNER_UUID)).orElse(null);
   }

   public boolean isOwnedBy(LivingEntity entity) {
      return entity == this.getOwner();
   }

   public boolean isFacingLeft() {
      return this.corner == 0 || this.corner == 1;
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public InteractionResult interact(Player player, InteractionHand hand) {
      if (this.isOwnedBy(player) && player.isShiftKeyDown()) {
         if (!this.level().isClientSide()) {
            this.discard();
         }

         if (!player.getAbilities().instabuild) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack((ItemLike)ModItems.CLUSTER_CHARGE.get()));
         }
      }

      return InteractionResult.sidedSuccess(this.level().isClientSide());
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         if (this.tickCount == 16) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), ARMING_SOUND, SoundSource.BLOCKS, 1.0F, 1.0F);
         }

         if (this.tickCount >= 16) {
            this.spawnPortSparks();
         }

         if (this.tickCount >= 76 && this.shotsFired < 5 && (this.tickCount - 76) % 10 == 0) {
            this.fireGrenade(this.shotsFired);
            this.shotsFired++;
         }

         if (this.shotsFired >= 5) {
            this.discard();
         }
      }
   }

   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide() && this.tickCount >= 16 && this.tickCount <= 76) {
         ClientboundStopSoundPacket stopPacket = new ClientboundStopSoundPacket(ARMING_SOUND.getLocation(), SoundSource.BLOCKS);

         for (Player player : this.level().players()) {
            if (player instanceof ServerPlayer serverPlayer) {
               serverPlayer.connection.send(stopPacket);
            }
         }
      }

      super.remove(reason);
   }

   private void spawnPortSparks() {
      if (this.level() instanceof ServerLevel serverLevel) {
         Vec3 var4 = Vec3.atLowerCornerOf(this.direction.getOpposite().getNormal());
         Vec3 port = Vec3.atCenterOf(this.pos).add(var4.scale(0.45));
         serverLevel.sendParticles(
            (SimpleParticleType)ModParticleTypes.FIRE_STAR.get(), port.x, port.y, port.z, 2, var4.x * 0.35, var4.y * 0.35, var4.z * 0.35, 0.35
         );
      }
   }

   private void fireGrenade(int shotIndex) {
      if (!this.level().isClientSide()) {
         Direction launchDir = this.direction.getOpposite();
         Vec3 baseDir = Vec3.atLowerCornerOf(launchDir.getNormal());
         float angle = -30.0F + 15.0F * shotIndex;
         Vec3 dir = baseDir.yRot((float)Math.toRadians(angle));
         BlockPos behind = this.pos.relative(launchDir, 2);
         Vec3 spawn = Vec3.atCenterOf(behind).add(dir.scale(0.25));
         if (this.direction == Direction.UP) {
            Vec3 up = new Vec3(0.0, 1.0, 0.0);
            Vec3 side = baseDir.cross(up);
            if (side.lengthSqr() < 1.0E-6) {
               side = new Vec3(1.0, 0.0, 0.0);
            }

            side = side.normalize();
            double rad = Math.toRadians(angle);
            spawn = spawn.add(side.scale(5.0 * Math.sin(rad))).add(baseDir.scale(5.0 * (1.0 - Math.cos(rad))));
         }

         LivingEntity owner = this.getOwner();
         HandGrenadeEntity grenade = new HandGrenadeEntity(owner, this.level());
         grenade.setLife(40);
         grenade.setExplosionRadius(((Integer)ExplosionConfig.M67_GRENADE_EXPLOSION_RADIUS.get()).floatValue() / 3.0F);
         grenade.setPos(spawn.x, spawn.y, spawn.z);
         grenade.shoot(dir.x, dir.y, dir.z, 0.87F, 0.0F);
         this.level().playSound(null, this.getX(), this.getY(), this.getZ(), FIRE_SOUND, SoundSource.BLOCKS, 1.0F, 1.0F);
         this.level().addFreshEntity(grenade);
      }
   }
}
