package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, priority = 1500)
public abstract class RemoteAircraftCameraMixin {
   @Shadow(aliases = "Lnet/minecraft/client/Camera;setRotation(FF)V")
   protected abstract void setRotation(float var1, float var2);

   @Shadow(aliases = "Lnet/minecraft/client/Camera;setPosition(DDD)V")
   protected abstract void setPosition(double var1, double var3, double var5);

   @Inject(
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0),
      method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
      cancellable = true
   )
   private void dragonrise$remoteSeatCamera(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTicks, CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get())) {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               if (EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) instanceof ShuangweixieEntity aircraft) {
                  CameraType type = mc.options.getCameraType();
                  if (type == CameraType.FIRST_PERSON || type == CameraType.THIRD_PERSON_BACK) {
                     Vec3 seatCam = aircraft.getCameraPosition(partialTicks, player, false, true);
                     if (seatCam != null) {
                        this.setRotation(aircraft.getYaw(partialTicks), aircraft.getPitch(partialTicks));
                        this.setPosition(seatCam.x, seatCam.y, seatCam.z);
                        ci.cancel();
                     }
                  }
               }
            }
         }
      }
   }
}
