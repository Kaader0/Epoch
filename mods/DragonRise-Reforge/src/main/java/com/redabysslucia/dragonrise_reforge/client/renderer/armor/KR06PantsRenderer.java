package com.redabysslucia.dragonrise_reforge.client.renderer.armor;

import com.redabysslucia.dragonrise_reforge.client.model.armor.KR06PantsModel;
import com.redabysslucia.dragonrise_reforge.item.armor.KR06Pants;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class KR06PantsRenderer extends GeoArmorRenderer<KR06Pants> {
   public KR06PantsRenderer() {
      super(new KR06PantsModel());
      this.body = new GeoBone(null, "armorBody", false, 0.0, false, false);
      this.rightArm = new GeoBone(null, "armorRightArm", false, 0.0, false, false);
      this.leftArm = new GeoBone(null, "armorLeftArm", false, 0.0, false, false);
      this.head = new GeoBone(null, "armorHead", false, 0.0, false, false);
      this.rightLeg = new GeoBone(null, "armorRightLeg", false, 0.0, false, false);
      this.leftLeg = new GeoBone(null, "armorLeftLeg", false, 0.0, false, false);
   }

   public RenderType getRenderType(KR06Pants animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
