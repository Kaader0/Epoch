package com.redabysslucia.dragonrise_reforge.client.renderer.armor;

import com.redabysslucia.dragonrise_reforge.client.model.armor.UkrainianSoldierPantsModel;
import com.redabysslucia.dragonrise_reforge.item.armor.UkrainianSoldierPants;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class UkrainianSoldierPantsRenderer extends GeoArmorRenderer<UkrainianSoldierPants> {
   public UkrainianSoldierPantsRenderer() {
      super(new UkrainianSoldierPantsModel());
      this.body = new GeoBone(null, "armorBody", false, 0.0, false, false);
      this.rightArm = new GeoBone(null, "armorRightArm", false, 0.0, false, false);
      this.leftArm = new GeoBone(null, "armorLeftArm", false, 0.0, false, false);
      this.head = new GeoBone(null, "armorHead", false, 0.0, false, false);
      this.rightLeg = new GeoBone(null, "armorRightLeg", false, 0.0, false, false);
      this.leftLeg = new GeoBone(null, "armorLeftLeg", false, 0.0, false, false);
      this.rightBoot = new GeoBone(null, "armorRightBoot", false, 0.0, false, false);
      this.leftBoot = new GeoBone(null, "armorLeftBoot", false, 0.0, false, false);
   }

   protected void applyBoneVisibilityBySlot(EquipmentSlot slot) {
      super.applyBoneVisibilityBySlot(slot);
      if (slot == EquipmentSlot.LEGS) {
         if (this.rightBoot != null) {
            this.setBoneVisible(this.rightBoot, true);
         }

         if (this.leftBoot != null) {
            this.setBoneVisible(this.leftBoot, true);
         }
      }
   }

   public RenderType getRenderType(UkrainianSoldierPants animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
      return RenderType.entityTranslucent(this.getTextureLocation(animatable));
   }
}
