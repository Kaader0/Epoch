package com.redabysslucia.dragonrise_reforge.item;

import com.redabysslucia.dragonrise_reforge.entities.special.StarShellEntity;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SignalGunItem extends Item {
   private static final int COOLDOWN_TICKS = 20;
   private static final ResourceLocation SBW_FLARE_AMMO = ResourceLocation.fromNamespaceAndPath("superbwarfare", "flying_flare_ammo");

   public SignalGunItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide()) {
         if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return InteractionResultHolder.fail(stack);
         }

         if (!player.getAbilities().instabuild) {
            int slot = findAmmoSlot(player);
            if (slot < 0) {
               player.displayClientMessage(Component.translatable("message.dragonrise_reforge.signal_gun.need_ammo"), true);
               return InteractionResultHolder.fail(stack);
            }

            player.getInventory().removeItem(slot, 1);
         }

         Vec3 look = player.getLookAngle();
         StarShellEntity shell = new StarShellEntity((EntityType<? extends StarShellEntity>)ModEntities.STAR_SHELL.get(), level);
         Vec3 pos = player.getEyePosition(1.0F).add(look.scale(0.6));
         shell.setPos(pos.x, pos.y - 0.15, pos.z);
         shell.launch(look, 1.0F);
         level.addFreshEntity(shell);
         player.getCooldowns().addCooldown(stack.getItem(), 20);
         level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.2F, 0.9F);
      } else {
         if (!player.getAbilities().instabuild && findAmmoSlot(player) < 0) {
            player.displayClientMessage(Component.translatable("message.dragonrise_reforge.signal_gun.need_ammo"), true);
            return InteractionResultHolder.fail(stack);
         }

         level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.2F, 0.9F, false);
      }

      return InteractionResultHolder.consume(stack);
   }

   private static int findAmmoSlot(Player player) {
      Item ammo = (Item)BuiltInRegistries.ITEM.get(SBW_FLARE_AMMO);
      if (ammo == null) {
         return -1;
      } else {
         Inventory inv = player.getInventory();

         for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(ammo)) {
               return i;
            }
         }

         return -1;
      }
   }
}
