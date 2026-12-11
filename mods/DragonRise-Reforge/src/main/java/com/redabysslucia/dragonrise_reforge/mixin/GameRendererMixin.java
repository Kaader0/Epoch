package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.client.R6DroneClientLookup;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
   @Inject(at = @At("HEAD"), method = "getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F", cancellable = true)
   private static void getNightVisionScale(LivingEntity living, float num, CallbackInfoReturnable<Float> callback) {
      callback.setReturnValue(0.0F);
   }

   @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
   private void dr$hideHeldItemForR6Drone(Camera camera, float partialTick, Matrix4f matrix, CallbackInfo ci) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         ItemStack stack = mc.player.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get())) {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               if (R6DroneClientLookup.findDrone(mc.player.level(), tag.getString("LinkedDrone")) != null) {
                  ci.cancel();
               }
            }
         }
      }
   }
}
