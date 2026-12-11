package com.redabysslucia.dragonrise_reforge.client.renderer.armor;

import com.redabysslucia.dragonrise_reforge.client.model.armor.Desert07ChestModel;
import com.redabysslucia.dragonrise_reforge.item.armor.Desert07Chest;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class Desert07ChestRenderer extends GeoArmorRenderer<Desert07Chest> {
   public Desert07ChestRenderer() {
      super(new Desert07ChestModel());
      this.body = new GeoBone(null, "armorBody", false, 0.0, false, false);
      this.rightArm = new GeoBone(null, "armorRightArm", false, 0.0, false, false);
      this.leftArm = new GeoBone(null, "armorLeftArm", false, 0.0, false, false);
      this.head = new GeoBone(null, "armorHead", false, 0.0, false, false);
   }

   public RenderType getRenderType(Desert07Chest animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
