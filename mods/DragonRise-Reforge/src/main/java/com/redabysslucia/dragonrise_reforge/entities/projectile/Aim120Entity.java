package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.entity.projectile.Agm65Entity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public class Aim120Entity extends Agm65Entity {
   private static final float MAX_TURN_SPEED_PER_TICK = 0.9F;
   private static final double PROXIMITY_FUZE_RADIUS = 5.0;
   private static final double MIN_TRACK_HEIGHT = 25.0;
   private static final int LOW_ALT_CHECK_INTERVAL = 20;
   private boolean inertialGuidance;
   private Vec3 lastKnownTargetPos;
   private int lowAltCheckTick;

   public Aim120Entity(EntityType<? extends Agm65Entity> type, Level level) {
      super(type, level);
   }

   public void turn(Vec3 vec3, float turnSpeed) {
      super.turn(this.recalculateToVec(), Math.min(turnSpeed, 0.9F));
   }

   private Vec3 recalculateToVec() {
      Vec3 toVec = this.getLookAngle();
      if (this.inertialGuidance) {
         if (this.lastKnownTargetPos != null && this.level() instanceof ServerLevel) {
            toVec = RangeTool.calculateFiringSolution(this.position(), this.lastKnownTargetPos, Vec3.ZERO, this.getDeltaMovement().length(), 0.0);
         }

         return toVec;
      } else {
         Entity entity = EntityFindUtil.findEntity(this.level(), this.getTargetUUID());
         if (this.getGuideType() == 0) {
            if (!this.getTargetUUID().equals("none") && entity != null && this.level() instanceof ServerLevel) {
               Vec3 targetPos = new Vec3(entity.getX(), entity.getY() + (entity instanceof EnderDragon ? -2 : 0), entity.getZ());
               toVec = RangeTool.calculateFiringSolution(this.position(), targetPos, entity.getDeltaMovement(), this.getDeltaMovement().length(), 0.0);
            }
         } else if (this.level() instanceof ServerLevel && this.getTargetPos() != null) {
            toVec = RangeTool.calculateFiringSolution(this.position(), this.getTargetPos(), Vec3.ZERO, this.getDeltaMovement().length(), 0.0);
         }

         return toVec;
      }
   }

   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel && this.isAlive()) {
         Entity owner = this.getOwner();
         Entity shooterVehicle = owner != null ? owner.getVehicle() : null;
         List<VehicleEntity> vehicles = this.level().getEntitiesOfClass(VehicleEntity.class, this.getBoundingBox().inflate(5.0), v -> v != shooterVehicle);
         if (!vehicles.isEmpty()) {
            this.discard();
            this.causeExplode(this.position());
            return;
         }

         if (++this.lowAltCheckTick >= 20) {
            this.lowAltCheckTick = 0;
            this.updateGuidanceState();
         }
      }
   }

   private void updateGuidanceState() {
      if (this.level() instanceof ServerLevel) {
         Entity target = EntityFindUtil.findEntity(this.level(), this.getTargetUUID());
         boolean hasTarget = this.getGuideType() == 0 && !this.getTargetUUID().equals("none") && target != null;
         if (hasTarget) {
            this.lastKnownTargetPos = target.position();
            double heightAboveGround = target.getY()
               - this.level().getHeight(Types.WORLD_SURFACE, target.blockPosition().getX(), target.blockPosition().getZ());
            if (heightAboveGround < 25.0) {
               this.enterInertialGuidance();
            } else {
               this.inertialGuidance = false;
            }
         } else if (this.lastKnownTargetPos != null) {
            this.enterInertialGuidance();
         }
      }
   }

   private void enterInertialGuidance() {
      if (!this.inertialGuidance) {
         this.inertialGuidance = true;
      }
   }
}
