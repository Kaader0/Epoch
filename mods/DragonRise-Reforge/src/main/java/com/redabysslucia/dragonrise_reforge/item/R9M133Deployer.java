package com.redabysslucia.dragonrise_reforge.item;

import com.redabysslucia.dragonrise_reforge.entities.atmg.R9M133Entity;
import com.redabysslucia.dragonrise_reforge.init.ModEntities;
import java.util.Objects;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class R9M133Deployer extends Item {
   public R9M133Deployer() {
      super(new Properties().rarity(Rarity.EPIC));
   }

   @NotNull
   public InteractionResult useOn(UseOnContext pContext) {
      Level level = pContext.getLevel();
      if (!(level instanceof ServerLevel)) {
         return InteractionResult.SUCCESS;
      } else {
         ItemStack stack = pContext.getItemInHand();
         BlockPos clickedPos = pContext.getClickedPos();
         Direction direction = pContext.getClickedFace();
         Player player = pContext.getPlayer();
         if (player == null) {
            return InteractionResult.PASS;
         } else {
            BlockState blockstate = level.getBlockState(clickedPos);
            BlockPos pos;
            if (blockstate.getCollisionShape(level, clickedPos).isEmpty()) {
               pos = clickedPos;
            } else {
               pos = clickedPos.relative(direction);
            }

            R9M133Entity R9M133Entity = new R9M133Entity((EntityType<R9M133Entity>)ModEntities.R9M133.get(), level);
            R9M133Entity.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
            double yOffset = this.getYOffset(level, pos, !Objects.equals(clickedPos, pos) && direction == Direction.UP, R9M133Entity.getBoundingBox());
            R9M133Entity.moveTo(pos.getX() + 0.5, pos.getY() + yOffset, pos.getZ() + 0.5);
            level.addFreshEntity(R9M133Entity);
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }

            level.gameEvent(pContext.getPlayer(), GameEvent.ENTITY_PLACE, clickedPos);
            return InteractionResult.CONSUME;
         }
      }
   }

   public double getYOffset(LevelReader pLevel, BlockPos pPos, boolean pShouldOffsetYMore, AABB pBox) {
      AABB aabb = new AABB(pPos);
      if (pShouldOffsetYMore) {
         aabb = aabb.expandTowards(0.0, -1.0, 0.0);
      }

      Iterable<VoxelShape> iterable = pLevel.getCollisions(null, aabb);
      return 1.0 + Shapes.collide(Axis.Y, pBox, iterable, pShouldOffsetYMore ? -2.0 : -1.0);
   }

   @ParametersAreNonnullByDefault
   @NotNull
   public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
      ItemStack itemstack = pPlayer.getItemInHand(pHand);
      BlockHitResult blockhitresult = getPlayerPOVHitResult(pLevel, pPlayer, Fluid.SOURCE_ONLY);
      if (blockhitresult.getType() != Type.BLOCK) {
         return InteractionResultHolder.pass(itemstack);
      } else if (!(pLevel instanceof ServerLevel)) {
         return InteractionResultHolder.success(itemstack);
      } else {
         BlockPos blockpos = blockhitresult.getBlockPos();
         if (!(pLevel.getBlockState(blockpos).getBlock() instanceof LiquidBlock)) {
            return InteractionResultHolder.pass(itemstack);
         } else if (pLevel.mayInteract(pPlayer, blockpos) && pPlayer.mayUseItemAt(blockpos, blockhitresult.getDirection(), itemstack)) {
            R9M133Entity R9M133Entity = new R9M133Entity((EntityType<R9M133Entity>)ModEntities.R9M133.get(), pLevel);
            R9M133Entity.setPos(blockpos.getX() + 0.5, blockpos.getY(), blockpos.getZ() + 0.5);
            pLevel.addFreshEntity(R9M133Entity);
            if (!pPlayer.getAbilities().instabuild) {
               itemstack.shrink(1);
            }

            pPlayer.awardStat(Stats.ITEM_USED.get(this));
            pLevel.gameEvent(pPlayer, GameEvent.ENTITY_PLACE, R9M133Entity.position());
            return InteractionResultHolder.consume(itemstack);
         } else {
            return InteractionResultHolder.fail(itemstack);
         }
      }
   }
}
