package com.redabysslucia.dragonrise_reforge.client.model.armor;

import com.redabysslucia.dragonrise_reforge.item.armor.MSVChest;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MSVChestModel extends GeoModel<MSVChest> {
   public ResourceLocation getAnimationResource(MSVChest object) {
      return null;
   }

   public ResourceLocation getModelResource(MSVChest object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "geo/msv_chest.geo.json");
   }

   public ResourceLocation getTextureResource(MSVChest object) {
      return ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "textures/armor/msv_chest.png");
   }
}
