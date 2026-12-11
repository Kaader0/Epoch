package com.redabysslucia.dragonrise_reforge.client.model.armor;

import com.redabysslucia.dragonrise_reforge.item.armor.FASTHelmet;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FASTHelmetModel extends GeoModel<FASTHelmet> {
   public ResourceLocation getAnimationResource(FASTHelmet object) {
      return null;
   }

   public ResourceLocation getModelResource(FASTHelmet object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/fast_helmet.geo.json");
   }

   public ResourceLocation getTextureResource(FASTHelmet object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/armor/fast_helmet.png");
   }
}
