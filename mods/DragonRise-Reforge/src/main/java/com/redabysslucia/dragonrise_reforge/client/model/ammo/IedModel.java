package com.redabysslucia.dragonrise_reforge.client.model.ammo;

import com.redabysslucia.dragonrise_reforge.entities.IedEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class IedModel extends GeoModel<IedEntity> {
   public ResourceLocation getModelResource(IedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/ied.geo.json");
   }

   public ResourceLocation getTextureResource(IedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/ied.png");
   }

   public ResourceLocation getAnimationResource(IedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "animations/bedrock/entity/ied.animation.json");
   }
}
