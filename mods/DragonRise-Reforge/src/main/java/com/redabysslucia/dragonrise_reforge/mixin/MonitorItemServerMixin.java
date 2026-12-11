package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.special.R6DroneEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MonitorItem.class)
public class MonitorItemServerMixin {
   @Inject(method = "inventoryTick", at = @At("HEAD"), cancellable = true)
   private void dr$keepUsingForR6DroneServer(ItemStack stack, Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
      if (selected) {
         if (level instanceof ServerLevel serverLevel) {
            if (stack.is((Item)ModItems.MONITOR.get())) {
               CompoundTag tag = NBTTool.getTag(stack);
               if (tag != null && tag.getBoolean("Using")) {
                  String linked = tag.getString("LinkedDrone");
                  if (R6DroneEntity.findServerDrone(serverLevel, linked) != null) {
                     ci.cancel();
                  }
               }
            }
         }
      }
   }
}
