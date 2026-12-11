package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.redabysslucia.dragonrise_reforge.entities.utils.IVehicleBackground;
import com.redabysslucia.dragonrise_reforge.utils.GeoBasedParticleUtil;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class T80Entity extends VehicleEntity implements IVehicleBackground {
   public T80Entity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public void vehicleShoot(LivingEntity living, UUID uuid, Vec3 targetPos) {
      if (living != null) {
         Level level = living.level();
         if (level instanceof ServerLevel && living == this.getFirstPassenger() && this.getWeaponIndex(0) == 0) {
            ParticleTool.spawnBigCannonMuzzleParticles(this.getShootVec(living, 1.0F), this.getShootPos(living, 1.0F), (ServerLevel)level, this);
         }
      }

      super.vehicleShoot(living, uuid, targetPos);
   }

   public void tick() {
      super.tick();
      if (this.tickCount % 1 == 0 && this.hasPlayerOperator()) {
         GeoBasedParticleUtil.spawnParticlesFromManualPosition(this, 0.0, 21.4995, 64.7884);
      }
   }

   private boolean hasPlayerOperator() {
      return !this.getPassengers().isEmpty() ? this.getPassengers().get(0) instanceof Player : false;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public ResourceLocation getBackgroundTexture() {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null) {
         return null;
      } else {
         int seatIndex = this.getSeatIndex(player);
         if (seatIndex == 0) {
            return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/overlay/vehicle/hud/testcroos1.png");
         } else {
            return seatIndex == 1 ? ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/overlay/vehicle/hud/testcroos2.png") : null;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public boolean shouldRenderBackground() {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null) {
         return false;
      } else {
         int seatIndex = this.getSeatIndex(player);
         return seatIndex == 0 || seatIndex == 1;
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public float getBackgroundAlpha() {
      return 1.0F;
   }
}
