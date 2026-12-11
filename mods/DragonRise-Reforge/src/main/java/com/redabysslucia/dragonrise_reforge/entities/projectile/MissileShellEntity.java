package com.redabysslucia.dragonrise_reforge.entities.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MissileShellEntity extends Entity implements GeoEntity {
   public static final int LIFETIME_TICKS = 60;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public MissileShellEntity(EntityType<? extends MissileShellEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.noPhysics = true;
      this.setInvulnerable(true);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(ControllerRegistrar data) {
   }

   protected void defineSynchedData(Builder builder) {
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
   }

   @NotNull
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }

   public void eject(Vec3 position, Vec3 velocity) {
      this.setPos(position.x, position.y, position.z);
      this.setDeltaMovement(velocity);
      Vec3 dir = velocity.normalize();
      this.setYRot((float)(Mth.atan2(dir.x, dir.z) * 180.0F / (float)Math.PI));
      this.setXRot((float)(-Mth.atan2(dir.y, dir.horizontalDistance()) * 180.0F / (float)Math.PI));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount > 60) {
         this.discard();
      } else {
         Vec3 motion = this.getDeltaMovement();
         Vec3 next = new Vec3(motion.x * 0.985, motion.y - 0.045, motion.z * 0.985);
         if (next.y < 0.0 && !this.level().noCollision(this, this.getBoundingBox().move(next))) {
            next = new Vec3(next.x * 0.6, 0.0, next.z * 0.6);
         }

         this.setDeltaMovement(next);
         this.move(MoverType.SELF, next);
         this.yRotO = this.getYRot();
         this.xRotO = this.getXRot();
      }
   }
}
