package com.redabysslucia.dragonrise_reforge.entities.special;

import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.redabysslucia.dragonrise_reforge.init.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AttackDroneEntity extends R6DroneEntity {
   private static final int SHOOT_COOLDOWN = 80;
   private static final float PROJECTILE_VELOCITY = 30.0F;
   private static final float PROJECTILE_DAMAGE = 5.0F;
   private static final float PROJECTILE_SPREAD = 0.5F;
   private static final int PROJECTILE_LIFE = 4;
   private int shootCooldown;
   private boolean firing;

   public AttackDroneEntity(EntityType<? extends AttackDroneEntity> type, Level level) {
      super(type, level);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         if (this.shootCooldown > 0) {
            this.shootCooldown--;
         }

         Player controller = this.getController();
         if (controller != null && this.isMonitorControlling(controller)) {
            if (this.firing && this.shootCooldown <= 0) {
               this.shoot();
               this.shootCooldown = 80;
            }
         } else {
            this.firing = false;
         }
      }
   }

   private void shoot() {
      Player controller = this.getController();
      if (controller != null) {
         ProjectileEntity projectile = new ProjectileEntity((EntityType)ModEntities.PROJECTILE.get(), this.level());
         projectile.setDamage(5.0F);
         projectile.setVelocity(30.0F);
         projectile.setCustomGravity(0.0F);
         projectile.setLife(4);
         projectile.shooter(this);
         Vec3 pos = this.position().add(this.getLookAngle().scale(0.5)).add(0.0, 0.1, 0.0);
         projectile.setPos(pos.x, pos.y, pos.z);
         Vec3 dir = controller.getLookAngle();
         projectile.shoot(dir.x, dir.y, dir.z, 30.0F, 0.5F);
         this.level().addFreshEntity(projectile);
         SoundEvent fireSound = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("superbwarfare", "awm_fire_1p_s"));
         this.playDroneSound(fireSound, 1.0F);
      }
   }

   @Override
   protected Item getDeployItem() {
      return (Item)ModItems.ATTACK_DRONE.get();
   }

   @Override
   public void processInput(short keys) {
      super.processInput(keys);
      this.firing = (keys & 32) > 0;
   }
}
