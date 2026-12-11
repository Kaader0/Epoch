package com.redabysslucia.dragonrise_reforge.items;

import com.redabysslucia.dragonrise_reforge.client.model.item.PhoneItemModel;
import com.redabysslucia.dragonrise_reforge.entities.IedEntity;
import com.redabysslucia.dragonrise_reforge.init.ModSounds;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PhoneItem extends Item implements GeoItem {
   public static final int RING_TICKS = 202;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public PhoneItem() {
      super(new Properties().stacksTo(1));
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide) {
         level.playSound(null, player.blockPosition(), (SoundEvent)ModSounds.IED.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

         for (IedEntity bomb : level.getEntitiesOfClass(IedEntity.class, player.getBoundingBox().inflate(256.0), e -> e.getOwner() == player)) {
            level.playSound(null, bomb.blockPosition(), (SoundEvent)ModSounds.IED.get(), SoundSource.BLOCKS, 2.0F, 1.0F);
            bomb.armFuse(202);
         }
      }

      player.getCooldowns().addCooldown(this, 202);
      return InteractionResultHolder.consume(stack);
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private GeoItemRenderer<PhoneItem> itemRenderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.itemRenderer == null) {
               this.itemRenderer = new GeoItemRenderer(new PhoneItemModel());
            }

            return this.itemRenderer;
         }
      });
   }

   public void registerControllers(ControllerRegistrar controllers) {
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
