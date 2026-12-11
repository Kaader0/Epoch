package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.entities.utils.IVehicleBackground;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ZTZ99AEntity extends VehicleEntity implements IVehicleBackground {
   private final Float[][] PitchAdjustments = new Float[][]{{180.0F, 180.0F, 180.0F, 4.0F, -4.0F}, {-180.0F, -180.0F, 180.0F, 4.0F, -4.0F}};

   public ZTZ99AEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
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
         if (seatIndex == this.getTurretControllerIndex()) {
            return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/overlay/vehicle/hud/testcroos3.png");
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
         return seatIndex == this.getTurretControllerIndex() || seatIndex == 1;
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public float getBackgroundAlpha() {
      return 1.0F;
   }
}
