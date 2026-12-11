package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.entity.projectile.Agm65Entity;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Agm65CustomEntity extends Agm65Entity {
   private static final float MAX_TURN_SPEED_PER_TICK = 0.5F;
   private static final double LOFT_THRESHOLD = 300.0;
   private static final double LOFT_HEIGHT_FACTOR = 0.05;

   public Agm65CustomEntity(EntityType<? extends Agm65Entity> type, Level level) {
      super(type, level);
   }

   public void turn(Vec3 vec3, float turnSpeed) {
      super.turn(this.recalculateToVec(), Math.min(turnSpeed, 0.5F));
   }

   private Vec3 recalculateToVec() {
      Vec3 toVec = this.getLookAngle();
      Entity entity = EntityFindUtil.findEntity(this.level(), this.getTargetUUID());
      if (this.getGuideType() == 0) {
         if (!this.getTargetUUID().equals("none") && entity != null && this.level() instanceof ServerLevel) {
            double dis = entity.position().vectorTo(this.position()).horizontalDistance();
            double height = dis > 300.0 ? 0.05 * (dis - 300.0) : 0.0;
            Vec3 targetPos = new Vec3(entity.getX(), entity.getY() + (entity instanceof EnderDragon ? -2 : 0) + height, entity.getZ());
            toVec = RangeTool.calculateFiringSolution(this.position(), targetPos, entity.getDeltaMovement(), this.getDeltaMovement().length(), 0.0);
         }
      } else if (this.level() instanceof ServerLevel && this.getTargetPos() != null) {
         double dis = this.getTargetPos().vectorTo(this.position()).horizontalDistance();
         double height = dis > 300.0 ? 0.05 * (dis - 300.0) : 0.0;
         Vec3 targetPos = this.getTargetPos().add(0.0, height, 0.0);
         toVec = RangeTool.calculateFiringSolution(this.position(), targetPos, Vec3.ZERO, this.getDeltaMovement().length(), 0.0);
      }

      return toVec;
   }
}
