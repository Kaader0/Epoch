package com.redabysslucia.dragonrise_reforge.client.model.armor;

import com.redabysslucia.dragonrise_reforge.item.armor.Ocean07Pants;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class Ocean07PantsModel extends GeoModel<Ocean07Pants> {
   public ResourceLocation getAnimationResource(Ocean07Pants object) {
      return null;
   }

   public ResourceLocation getModelResource(Ocean07Pants object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/ocean07_pants.geo.json");
   }

   public ResourceLocation getTextureResource(Ocean07Pants object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/armor/ocean07_pants.png");
   }
}
