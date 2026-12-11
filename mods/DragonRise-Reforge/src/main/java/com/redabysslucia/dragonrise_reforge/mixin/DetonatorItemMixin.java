package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.item.misc.DetonatorItem;
import com.redabysslucia.dragonrise_reforge.entities.IedEntity;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DetonatorItem.class, remap = false)
public class DetonatorItemMixin {
   @Inject(method = "getC4", at = @At("RETURN"), cancellable = true, remap = false)
   private static void dragonrise$excludeIed(Player player, Level level, CallbackInfoReturnable<List<Entity>> cir) {
      List<Entity> list = (List<Entity>)cir.getReturnValue();
      if (list != null && list.removeIf(e -> e instanceof IedEntity)) {
         cir.setReturnValue(list);
      }
   }
}
