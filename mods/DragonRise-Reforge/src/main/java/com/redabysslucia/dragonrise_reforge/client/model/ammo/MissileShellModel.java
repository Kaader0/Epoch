package com.redabysslucia.dragonrise_reforge.client.model.ammo;

import com.redabysslucia.dragonrise_reforge.entities.projectile.MissileShellEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MissileShellModel extends GeoModel<MissileShellEntity> {
   public ResourceLocation getAnimationResource(MissileShellEntity entity) {
      return null;
   }

   public ResourceLocation getModelResource(MissileShellEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/missileshell.geo.json");
   }

   public ResourceLocation getTextureResource(MissileShellEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/entity/missileshell.png");
   }
}
