package com.redabysslucia.dragonrise_reforge.client.model.armor;

import com.redabysslucia.dragonrise_reforge.item.armor.AljinHelmet;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AljinHelmetModel extends GeoModel<AljinHelmet> {
   public ResourceLocation getAnimationResource(AljinHelmet object) {
      return null;
   }

   public ResourceLocation getModelResource(AljinHelmet object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/aljin_helmet.geo.json");
   }

   public ResourceLocation getTextureResource(AljinHelmet object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/armor/aljin_helmet.png");
   }
}
