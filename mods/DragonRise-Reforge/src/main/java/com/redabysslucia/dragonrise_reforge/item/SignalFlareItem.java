package com.redabysslucia.dragonrise_reforge.item;

import com.atsuishio.superbwarfare.item.IDyeableSmokeItem;
import com.atsuishio.superbwarfare.tools.NBTTool;
import com.redabysslucia.dragonrise_reforge.entities.special.SignalFlareEntity;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SignalFlareItem extends Item implements IDyeableSmokeItem {
   public static final String TAG_COLOR_LOCAL = "Color";
   public static final String TAG_SMOKE_SECONDS = "SmokeSeconds";

   public SignalFlareItem(Properties properties) {
      super(properties);
   }

   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      player.startUsingItem(hand);
      return InteractionResultHolder.consume(player.getItemInHand(hand));
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
      if (living instanceof Player player) {
         int usedTicks = this.getUseDuration(stack, living) - timeLeft;
         if (usedTicks >= 5) {
            if (!level.isClientSide()) {
               float power = Math.min(usedTicks / 20.0F, 1.5F);
               Vec3 look = player.getLookAngle();
               Vec3 pos = player.getEyePosition(1.0F).add(look.scale(0.3));
               SignalFlareEntity flare = new SignalFlareEntity((EntityType<? extends SignalFlareEntity>)ModEntities.SIGNAL_FLARE.get(), level);
               flare.setPos(pos.x, pos.y - 0.1, pos.z);
               CompoundTag tag = NBTTool.getTag(stack);
               if (tag != null) {
                  if (tag.contains("Color")) {
                     flare.setSmokeColor(tag.getInt("Color"));
                  }

                  if (tag.contains("SmokeSeconds")) {
                     flare.setSmokeSeconds(tag.getFloat("SmokeSeconds"));
                  }
               }

               flare.launch(look, power);
               level.addFreshEntity(flare);
            }

            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 1.0F);
         }
      }
   }

   public void setColor(ItemStack stack, int color) {
      CompoundTag tag = NBTTool.getTag(stack);
      tag.putInt("Color", color);
      NBTTool.saveTag(stack, tag);
   }

   public int getColor(ItemStack stack) {
      CompoundTag tag = NBTTool.getTag(stack);
      return tag != null && tag.contains("Color") ? tag.getInt("Color") : 16777215;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      CompoundTag tag = NBTTool.getTag(stack);
      if (tag != null && tag.contains("Color")) {
         tooltipComponents.add(Component.translatable("des.dragonrise_reforge.signal_flare.color").withStyle(ChatFormatting.GRAY));
      }

      if (tag != null && tag.contains("SmokeSeconds")) {
         tooltipComponents.add(
            Component.translatable("des.dragonrise_reforge.signal_flare.time", new Object[]{String.format("%.0f", tag.getFloat("SmokeSeconds"))})
               .withStyle(ChatFormatting.GRAY)
         );
      }
   }
}
