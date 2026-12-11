package com.redabysslucia.dragonrise_reforge.client.model.item;

import com.redabysslucia.dragonrise_reforge.items.PhoneItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class PhoneItemModel extends GeoModel<PhoneItem> {
   public ResourceLocation getModelResource(PhoneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/phone.geo.json");
   }

   public ResourceLocation getTextureResource(PhoneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/phone.png");
   }

   public ResourceLocation getAnimationResource(PhoneItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "animations/bedrock/entity/ied.animation.json");
   }
}
