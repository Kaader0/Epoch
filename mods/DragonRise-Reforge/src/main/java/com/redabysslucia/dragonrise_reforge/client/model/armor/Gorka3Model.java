package com.redabysslucia.dragonrise_reforge.client.model.armor;

import com.redabysslucia.dragonrise_reforge.item.armor.Gorka3;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class Gorka3Model extends GeoModel<Gorka3> {
   public ResourceLocation getAnimationResource(Gorka3 object) {
      return null;
   }

   public ResourceLocation getModelResource(Gorka3 object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/gorka3.geo.json");
   }

   public ResourceLocation getTextureResource(Gorka3 object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/armor/gorka3.png");
   }
}
