package com.redabysslucia.dragonrise_reforge.client.renderer.armor;

import com.redabysslucia.dragonrise_reforge.client.model.armor.Gorka3LeggingsModel;
import com.redabysslucia.dragonrise_reforge.item.armor.Gorka3Leggings;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class Gorka3LeggingsRenderer extends GeoArmorRenderer<Gorka3Leggings> {
   public Gorka3LeggingsRenderer() {
      super(new Gorka3LeggingsModel());
      this.body = new GeoBone(null, "armorBody", true, 0.0, false, false);
      this.rightLeg = new GeoBone(null, "armorRightLeg", true, 0.0, false, false);
      this.leftLeg = new GeoBone(null, "armorLeftLeg", true, 0.0, false, false);
   }

   public RenderType getRenderType(Gorka3Leggings animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
