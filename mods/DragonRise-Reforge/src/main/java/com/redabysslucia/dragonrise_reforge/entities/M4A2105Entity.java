package com.redabysslucia.dragonrise_reforge.entities;

import com.redabysslucia.dragonrise_reforge.entities.utils.IVehicleBackground;
import com.redabysslucia.dragonrise_reforge.entities.utils.SyncCameraVehicle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class M4A2105Entity extends SyncCameraVehicle implements IVehicleBackground {
   public M4A2105Entity(EntityType<?> pEntityType, Level pLevel) {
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
         if (seatIndex == 0) {
            return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/overlay/vehicle/hud/testcroos2.png");
         } else {
            return seatIndex == 1 ? ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/overlay/vehicle/hud/shermancroos.png") : null;
         }
      }
   }

   public int getTrackAnimationLength() {
      return 80;
   }

   public float getTurretMaxHealth() {
      return 100.0F;
   }

   public float getWheelMaxHealth() {
      return 100.0F;
   }

   public float getEngineMaxHealth() {
      return 150.0F;
   }
}
