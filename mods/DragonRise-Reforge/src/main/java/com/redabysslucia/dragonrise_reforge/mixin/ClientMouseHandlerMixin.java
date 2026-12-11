package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.client.R6DroneClientLookup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientMouseHandler.class, remap = false)
public class ClientMouseHandlerMixin {
   @Inject(method = "changeSensitivity", at = @At("HEAD"), cancellable = true)
   private static void dr$keepSensitivityForR6Drone(double original, CallbackInfoReturnable<Double> cir) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (stack.is((Item)ModItems.MONITOR.get())) {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               if (R6DroneClientLookup.findDrone(player.level(), tag.getString("LinkedDrone")) != null) {
                  cir.setReturnValue(original);
               }
            }
         }
      }
   }
}
