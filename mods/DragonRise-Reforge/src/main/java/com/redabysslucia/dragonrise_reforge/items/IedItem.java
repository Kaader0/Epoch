package com.redabysslucia.dragonrise_reforge.items;

import com.atsuishio.superbwarfare.init.ModSounds;
import com.redabysslucia.dragonrise_reforge.client.model.item.IedItemModel;
import com.redabysslucia.dragonrise_reforge.entities.IedEntity;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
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

public class IedItem extends Item implements GeoItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public IedItem() {
      super(new Properties());
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide) {
         IedEntity entity = new IedEntity((EntityType<?>)ModEntities.IED.get(), level);
         entity.setPos(
            player.getX() + 0.25 * player.getLookAngle().x,
            player.getEyeY() - 0.2F + 0.25 * player.getLookAngle().y,
            player.getZ() + 0.25 * player.getLookAngle().z
         );
         entity.setDeltaMovement(0.5 * player.getLookAngle().x, 0.5 * player.getLookAngle().y, 0.5 * player.getLookAngle().z);
         entity.setOwnerUUID(player.getUUID());
         level.addFreshEntity(entity);
      }

      if (player instanceof ServerPlayer) {
         player.level().playSound(null, player.blockPosition(), (SoundEvent)ModSounds.C4_THROW.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      }

      player.getCooldowns().addCooldown(this, 20);
      if (!player.getAbilities().instabuild) {
         stack.shrink(1);
      }

      return InteractionResultHolder.consume(stack);
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private GeoItemRenderer<IedItem> itemRenderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.itemRenderer == null) {
               this.itemRenderer = new GeoItemRenderer(new IedItemModel());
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
