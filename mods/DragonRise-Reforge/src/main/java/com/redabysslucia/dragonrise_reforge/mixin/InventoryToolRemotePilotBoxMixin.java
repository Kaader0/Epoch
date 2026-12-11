package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.redabysslucia.dragonrise_reforge.entities.ShuangweixieEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InventoryTool.class, remap = false)
public class InventoryToolRemotePilotBoxMixin {
   @Inject(method = "hasCreativeAmmoBoxForVehicle", at = @At("HEAD"), cancellable = true, require = 0)
   private static void dragonrise$remotePilotCreativeBox(VehicleEntity vehicle, CallbackInfoReturnable<Boolean> cir) {
      if (vehicle instanceof ShuangweixieEntity aircraft) {
         Player controller = aircraft.getController();
         if (controller != null && InventoryTool.hasItem(controller, (Item)ModItems.CREATIVE_AMMO_BOX.get())) {
            cir.setReturnValue(true);
         }
      }
   }
}
