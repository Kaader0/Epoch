package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.entities.utils.VehicleDirectionArmor;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(VehicleEntity.class)
public abstract class VehicleDirectionArmorMixin {
   @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private float dragonrise$applyDirectionArmor(float amount, DamageSource source) {
      return VehicleDirectionArmor.apply((VehicleEntity)(Object)this, source, amount);
   }
}
