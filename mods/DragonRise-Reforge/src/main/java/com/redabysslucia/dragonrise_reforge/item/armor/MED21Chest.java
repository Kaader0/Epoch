package com.redabysslucia.dragonrise_reforge.item.armor;

import com.atsuishio.superbwarfare.tiers.ModArmorMaterial;
import com.redabysslucia.dragonrise_reforge.client.model.armor.MED21ChestModel;
import com.redabysslucia.dragonrise_reforge.client.renderer.armor.MED21ChestRenderer;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MED21Chest extends ArmorItem implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public MED21Chest() {
      super(ModArmorMaterial.CEMENTED_CARBIDE, Type.CHESTPLATE, new Properties());
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private GeoArmorRenderer<?> renderer;
         private GeoItemRenderer<MED21Chest> itemRenderer;

         public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
            if (this.renderer == null) {
               this.renderer = new MED21ChestRenderer();
            }

            this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
            return this.renderer;
         }

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.itemRenderer == null) {
               this.itemRenderer = new GeoItemRenderer(new MED21ChestModel());
            }

            return this.itemRenderer;
         }
      });
   }

   public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
      return super.getDefaultAttributeModifiers(stack);
   }

   public void registerControllers(ControllerRegistrar data) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
