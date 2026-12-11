package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import com.redabysslucia.dragonrise_reforge.util.RemotePilotHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VehicleEntity.class, remap = false)
public class VehicleChangeWeaponSoundMixin {
   @Redirect(
      method = "changeWeapon",
      require = 0,
      at = @At(
         value = "INVOKE",
         remap = true,
         target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
      )
   )
   private void dragonrise$changeWeaponSound(Level level, Player except, Entity entity, SoundEvent sound, SoundSource source, float volume, float pitch) {
      Dragonrise_reforge.LOGGER.info("[DR-SWITCH] 切换音效 {} @ {}", sound.getLocation(), entity.getStringUUID());
      RemotePilotHelper.playSoundForController(level, entity, except, entity, sound, source, volume, pitch);
   }
}
