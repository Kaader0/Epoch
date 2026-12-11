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

public class M113Entity extends SyncCameraVehicle implements IVehicleBackground {
   private float prevYRot;

   public M113Entity(EntityType<M113Entity> type, Level world) {
      super(type, world);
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
         return seatIndex == 0 ? ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/overlay/vehicle/hud/testcroos2.png") : null;
      }
   }
}
