package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.item.misc.MonitorItem;
import com.atsuishio.superbwarfare.item.misc.MonitorItem.Companion;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = DroneEntity.class, remap = false)
public class DroneUnlinkSafetyMixin {
   @Redirect(
      method = {
            "baseTick()V",
            "hitEntityCrash(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)V",
            "destroy()V",
            "interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"
      },
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/item/misc/MonitorItem$Companion;disLink(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/world/entity/player/Player;)V"
      )
   )
   private void dragonrise$disLinkOnlyIfPointsToMe(Companion companion, CompoundTag tag, Player player) {
      if (tag != null && player != null) {
         ItemStack stack = player.getMainHandItem();
         if (RemotePilotHelper.monitorPointsAt((Entity)(Object)this, stack)) {
            MonitorItem.disLink(tag, player);
            NBTTool.saveTag(stack, tag);
         }
      }
   }
}
