package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MonitorItem.class)
public class MonitorItemCameraMixin {
   @Inject(method = "use", at = @At("RETURN"))
   private void dragonrise$firstPersonForRemoteAircraft(
      Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir
   ) {
      if (level.isClientSide()) {
         ItemStack stack = player.getItemInHand(hand);
         if (stack.is((Item)ModItems.MONITOR.get())) {
            CompoundTag tag = NBTTool.getTag(stack);
            if (tag != null && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               DroneEntity drone = EntityFindUtil.findDrone(level, tag.getString("LinkedDrone"));
               if (drone instanceof ShuangweixieEntity) {
                  Minecraft mc = Minecraft.getInstance();
                  if (mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
                     mc.options.setCameraType(CameraType.FIRST_PERSON);
                  }
               }
            }
         }
      }
   }
}
