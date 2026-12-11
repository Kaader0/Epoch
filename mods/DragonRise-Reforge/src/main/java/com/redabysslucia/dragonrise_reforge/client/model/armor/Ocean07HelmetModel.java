package com.redabysslucia.dragonrise_reforge.client.model.armor;

import com.redabysslucia.dragonrise_reforge.item.armor.Ocean07Helmet;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class Ocean07HelmetModel extends GeoModel<Ocean07Helmet> {
   public ResourceLocation getAnimationResource(Ocean07Helmet object) {
      return null;
   }

   public ResourceLocation getModelResource(Ocean07Helmet object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/ocean07_helmet.geo.json");
   }

   public ResourceLocation getTextureResource(Ocean07Helmet object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/armor/ocean07_helmet.png");
   }
}
