package com.redabysslucia.dragonrise_reforge.entities.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class JdamErEntity extends GuidedBombEntity {
   private final BasicProjectileAnimationInstance<?> anim = this.level().isClientSide ? new BasicProjectileAnimationInstance(this, false) : null;

   public JdamErEntity(EntityType<? extends JdamErEntity> type, Level level) {
      super(type, level);
      this.setExplosionDamage(325.0F);
      this.setExplosionRadius(8.0F);
   }

   @Override
   protected double getCorrectionDegreesPerTick() {
      return 15.0;
   }

   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return this.anim;
   }

   @Override
   protected void updateTarget() {
      String uuid = this.getTargetUUID();
      if (uuid != null && !uuid.equals("none")) {
         Entity target = EntityFindUtil.findEntity(this.level(), uuid);
         if (target != null && target.isAlive()) {
            Vec3 targetPos = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
            this.setTargetPos(targetPos);
            this.currentTarget = targetPos;
            return;
         }

         if (this.getTargetPos() != null) {
            this.currentTarget = this.getTargetPos();
            return;
         }
      }

      super.updateTarget();
   }
}
