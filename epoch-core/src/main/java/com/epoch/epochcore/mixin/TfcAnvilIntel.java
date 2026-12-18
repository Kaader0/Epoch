package com.epoch.epochcore.mixin;

import com.epoch.epochcore.tech.TechServer;
import net.dries007.tfc.common.blockentities.AnvilBlockEntity;
import net.dries007.tfc.common.component.forge.ForgeStep;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Intelligence for working metal on a TFC anvil: each hammer hit that works the metal, and each weld. */
@Mixin(value = AnvilBlockEntity.class, remap = false)
public class TfcAnvilIntel {
    private static final double PER_HIT = 1;
    private static final double PER_WELD = 5;

    // Right after a valid step (hot enough, right tier, hammer in hand), where TFC plays the sparks.
    @Inject(method = "work", at = @At(value = "INVOKE",
            target = "Lnet/dries007/tfc/common/blockentities/AnvilBlockEntity;createForgingEffects()V"))
    private void epoch$hitIntel(ServerPlayer player, ForgeStep step, CallbackInfo ci) {
        TechServer.addIntel(player, PER_HIT);
    }

    @Inject(method = "weld", at = @At("RETURN"))
    private void epoch$weldIntel(Player player, CallbackInfoReturnable<InteractionResult> cir) {
        if (player instanceof ServerPlayer sp && cir.getReturnValue().consumesAction()) TechServer.addIntel(sp, PER_WELD);
    }
}
