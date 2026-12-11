package com.redabysslucia.dragonrise_reforge.entities;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.redabysslucia.dragonrise_reforge.init.ModSounds;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TerroristEntity extends Monster implements RangedAttackMob, GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public static final EntityDataAccessor<Boolean> RUNNER = SynchedEntityData.defineId(TerroristEntity.class, EntityDataSerializers.BOOLEAN);
   private int burstShotsRemaining = 0;
   private int burstTickCounter = 0;
   private int nextBurstTick = 0;
   private int shootAnimationTick = 0;

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public void registerControllers(ControllerRegistrar data) {
   }

   public TerroristEntity(EntityType<TerroristEntity> type, Level world) {
      super(type, world);
      this.xpReward = 40;
      this.setNoAi(false);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(RUNNER, false);
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData) {
      this.entityData.set(RUNNER, Math.random() < 0.3);
      if ((Boolean)this.entityData.get(RUNNER)) {
         AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (attribute != null) {
            attribute.addPermanentModifier(new AttributeModifier(Mod.ATTRIBUTE_MODIFIER, 0.4, Operation.ADD_MULTIPLIED_BASE));
         }
      } else {
         AttributeInstance attribute = this.getAttribute(Attributes.ATTACK_DAMAGE);
         if (attribute != null) {
            attribute.addPermanentModifier(new AttributeModifier(Mod.ATTRIBUTE_MODIFIER, 3.0, Operation.ADD_VALUE));
         }
      }

      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
      return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Runner", (Boolean)this.entityData.get(RUNNER));
   }

   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.entityData.set(RUNNER, compound.getBoolean("Runner"));
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new RangedBowAttackGoal<TerroristEntity>(this, 1.0, 30, 35.0F) {
         public boolean canUse() {
            return super.canUse() && !(Boolean)TerroristEntity.this.entityData.get(TerroristEntity.RUNNER) && TerroristEntity.this.nextBurstTick == 0;
         }
      });
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.4, false) {
         public boolean canUse() {
            return super.canUse() && (Boolean)TerroristEntity.this.entityData.get(TerroristEntity.RUNNER);
         }
      });
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(4, new FloatGoal(this));
      this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
      this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, Player.class, false, false));
   }

   protected void dropCustomDeathLoot(@NotNull ServerLevel level, @NotNull DamageSource source, boolean recentlyHitIn) {
      super.dropCustomDeathLoot(level, source, recentlyHitIn);
      double random = Math.random();
      if (random < 0.01) {
         this.spawnAtLocation(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
      } else if (random < 0.2) {
         this.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE));
      } else {
         this.spawnAtLocation(new ItemStack(Items.APPLE));
      }
   }

   public SoundEvent getAmbientSound() {
      return (SoundEvent)ModSounds.TERRORIST_IDLE.get();
   }

   @ParametersAreNonnullByDefault
   public void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound((SoundEvent)ModSounds.TERRORIST_STEP.get(), 0.25F, 1.0F);
   }

   @NotNull
   public SoundEvent getHurtSound(@NotNull DamageSource ds) {
      return (SoundEvent)ModSounds.TERRORIST_HURT.get();
   }

   @NotNull
   public SoundEvent getDeathSound() {
      return (SoundEvent)ModSounds.TERRORIST_DEATH.get();
   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
   }

   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
      if (this.shootAnimationTick > 0) {
         this.shootAnimationTick--;
      }

      if (this.burstShotsRemaining > 0) {
         this.burstTickCounter--;
         if (this.burstTickCounter <= 0) {
            LivingEntity target = this.getTarget();
            if (target != null) {
               this.fireProjectile(target);
            }

            this.burstShotsRemaining--;
            if (this.burstShotsRemaining > 0) {
               this.burstTickCounter = 2;
            }
         }
      }

      if (this.nextBurstTick > 0) {
         this.nextBurstTick--;
      }
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      this.fireProjectile(target);
      this.burstShotsRemaining = 3;
      this.burstTickCounter = 2;
      this.shootAnimationTick = 30;
      this.nextBurstTick = 20 + this.random.nextInt(20);
   }

   private void fireProjectile(LivingEntity target) {
      ProjectileEntity projectile = new ProjectileEntity((EntityType)ModEntities.PROJECTILE.get(), this.level());
      projectile.setOwner(this);
      projectile.setRGB(new float[]{1.0F, 0.87058824F, 0.15294118F});
      projectile.setDamage(4.0F);
      projectile.setCustomGravity(0.0F);
      projectile.velocity(15.0F);
      projectile.setPos(this.getEyePosition());
      double dx = target.getX() - this.getX();
      double dy = target.getEyeY() - this.getEyeY();
      double dz = target.getZ() - this.getZ();
      projectile.shoot(dx, dy, dz, 15.0F, 2.0F);
      this.playSound((SoundEvent)ModSounds.TERRORIST_SHOOT.get(), 5.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
      this.level().addFreshEntity(projectile);
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.28)
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.ARMOR, 12.0)
         .add(Attributes.ATTACK_DAMAGE, 8.0)
         .add(Attributes.FOLLOW_RANGE, 64.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.1);
   }

   public void die(@NotNull DamageSource source) {
      super.die(source);
   }

   protected void tickDeath() {
      this.deathTime++;
      if (this.deathTime == 140) {
         this.remove(RemovalReason.KILLED);
         this.dropExperience(this.getKillCredit());
      }
   }
}
