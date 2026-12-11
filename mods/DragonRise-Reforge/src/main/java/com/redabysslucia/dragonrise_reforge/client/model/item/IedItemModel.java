package com.redabysslucia.dragonrise_reforge.client.model.item;

import com.redabysslucia.dragonrise_reforge.items.IedItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class IedItemModel extends GeoModel<IedItem> {
   public ResourceLocation getModelResource(IedItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/ied.geo.json");
   }

   public ResourceLocation getTextureResource(IedItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/ied.png");
   }

   public ResourceLocation getAnimationResource(IedItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "animations/bedrock/entity/ied.animation.json");
   }
}
