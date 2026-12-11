package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.client.R6DroneClientLookup;
import com.redabysslucia.dragonrise_reforge.entities.special.R6DroneEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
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

@Mixin(Camera.class)
public abstract class R6DroneCameraMixin {
   @Shadow(aliases = "Lnet/minecraft/client/Camera;setRotation(FF)V")
   protected abstract void setRotation(float var1, float var2);

   @Shadow(aliases = "Lnet/minecraft/client/Camera;setPosition(DDD)V")
   protected abstract void setPosition(double var1, double var3, double var5);

   @Inject(
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0),
      method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
      cancellable = true
   )
   private void dr$onSetup(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTicks, CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get())) {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               R6DroneEntity drone = R6DroneClientLookup.findDrone(player.level(), tag.getString("LinkedDrone"));
               if (drone != null) {
                  this.setRotation(player.getYRot(), player.getXRot());
                  CameraType cameraType = mc.options.getCameraType();
                  Vec3 dronePos = drone.advanceSmoothPosition(partialTicks);
                  if (cameraType != CameraType.FIRST_PERSON && cameraType != CameraType.THIRD_PERSON_BACK) {
                     Vec3 look = player.getLookAngle();
                     Vec3 camPos = dronePos.add(look.scale(-2.5)).add(0.0, 0.6, 0.0);
                     this.setPosition(camPos.x, camPos.y, camPos.z);
                  } else {
                     double yawRad = Math.toRadians(player.getYRot());
                     Vec3 flatLook = new Vec3(-Mth.sin((float)yawRad), 0.0, Mth.cos((float)yawRad));
                     Vec3 camPos = dronePos.add(flatLook.scale(0.05)).add(0.0, 0.15, 0.0);
                     this.setPosition(camPos.x, camPos.y, camPos.z);
                  }

                  ci.cancel();
               }
            }
         }
      }
   }
}
