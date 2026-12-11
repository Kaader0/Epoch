package com.redabysslucia.dragonrise_reforge.mixin;

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen;
import com.atsuishio.superbwarfare.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import software.bernie.geckolib.animatable.GeoItem;

@Mixin(VehicleAssemblingScreen.class)
public abstract class VehicleAssemblingScreenMixin {
   @Redirect(
      method = "renderDefaultItemModel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;IILcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;I)V"
      )
   )
   private void redirectRenderStatic(
      ItemRenderer instance,
      ItemStack stack,
      ItemDisplayContext displayContext,
      int packedLight,
      int packedOverlay,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      Level level,
      int seed
   ) {
      if (stack.getItem() instanceof GeoItem && !stack.is((Item)ModItems.CONTAINER.get())) {
         IClientItemExtensions extensions = IClientItemExtensions.of(stack);
         BlockEntityWithoutLevelRenderer ber = extensions.getCustomRenderer();
         if (ber != null) {
            ber.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
            return;
         }
      }

      instance.renderStatic(stack, displayContext, packedLight, packedOverlay, poseStack, bufferSource, level, seed);
   }
}
