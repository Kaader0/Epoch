package com.redabysslucia.dragonrise_reforge.client.renderer.armor;

import com.redabysslucia.dragonrise_reforge.client.model.armor.UkrainianSoldierChestModel;
import com.redabysslucia.dragonrise_reforge.item.armor.UkrainianSoldierChest;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class UkrainianSoldierChestRenderer extends GeoArmorRenderer<UkrainianSoldierChest> {
   public UkrainianSoldierChestRenderer() {
      super(new UkrainianSoldierChestModel());
      this.body = new GeoBone(null, "armorBody", false, 0.0, false, false);
      this.rightArm = new GeoBone(null, "armorRightArm", false, 0.0, false, false);
      this.leftArm = new GeoBone(null, "armorLeftArm", false, 0.0, false, false);
      this.head = new GeoBone(null, "armorHead", false, 0.0, false, false);
   }

   public RenderType getRenderType(UkrainianSoldierChest animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
