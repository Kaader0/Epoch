package com.redabysslucia.dragonrise_reforge.entities.utils;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Aircraft;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Ship;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Tom6;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.WheelChair;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class VariableEngineVehicle extends DragonriseVehicleBase {
   private EngineInfo variableEngineCache;
   private List<EngineType> engineTypeList;
   private EngineType currentEngineType;
   private int engineTypeIndex = 0;
   private static final EntityDataAccessor<Integer> ENGINE_MODE = SynchedEntityData.defineId(VariableEngineVehicle.class, EntityDataSerializers.INT);
   private boolean gearEquipped;
   private float gearRotateAngle = 85.0F;

   public VariableEngineVehicle(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ENGINE_MODE, -1);
   }

   public void tick() {
      super.tick();
   }

   public void setEngineTypeList(List<EngineType> engineTypeList) {
      this.engineTypeList = engineTypeList;
      this.currentEngineType = engineTypeList.get(engineTypeList.size() - 1);
   }

   public void toggleChangeMode() {
      this.engineTypeIndex = (this.engineTypeIndex + 1) % this.engineTypeList.size();
      EngineType newMode = this.engineTypeList.get(this.engineTypeIndex);
      this.updateEngineCache(newMode);
   }

   public EngineType getCurrentEngineType() {
      if (this.level() != null && this.level().isClientSide()) {
         int ord = (Integer)this.entityData.get(ENGINE_MODE);
         EngineType[] values = EngineType.values();
         if (ord >= 0 && ord < values.length) {
            return values[ord];
         }
      }

      return this.currentEngineType;
   }

   private void syncEngineMode(EngineType type) {
      if (type != null) {
         this.entityData.set(ENGINE_MODE, type.ordinal());
      }
   }

   protected boolean forceGearEnabled() {
      return false;
   }

   protected boolean noGravityAndLiftInAircraftMode() {
      return false;
   }

   protected boolean cancelFakeNoseDropInAircraftMode() {
      return false;
   }

   private Aircraft applyAircraftTweaks(Aircraft ac) {
      if (this.forceGearEnabled() && !ac.getHasGear()) {
         ac.setHasGear(true);
      }

      if (this.noGravityAndLiftInAircraftMode()) {
         ac.setLiftSpeed(0.0F);
      }

      this.gearEquipped = ac.getHasGear();
      this.gearRotateAngle = ac.getGearRotateAngle();
      return ac;
   }

   private void tickHelicopterGear() {
      if (this.level() != null && !this.level().isClientSide()) {
         if (this.upInputDown()) {
            this.setUpInputDown(false);
            if (this.getSynchedGearRot() == 0.0F && !this.onGround()) {
               this.setGearUp(true);
            } else if (this.getSynchedGearRot() == 1.0F) {
               this.setGearUp(false);
            }
         }

         if (this.onGround()) {
            this.setGearUp(false);
         }

         this.setSynchedGearRot(this.getGearUp() ? Math.min(this.getSynchedGearRot() + 0.05F, 1.0F) : Math.max(this.getSynchedGearRot() - 0.05F, 0.0F));
         this.setGearRot(this.getSynchedGearRot() * this.gearRotateAngle);
      }
   }

   private void cancelFakeNoseDrop() {
      if (!this.onGround() && !this.isWreck() && this.tickCount > 5) {
         if (this.getCurrentEngineType() == EngineType.AIRCRAFT) {
            if (!(org.joml.Math.abs(this.getXRot()) >= 90.0F)) {
               Vec3 v = this.getDeltaMovement();
               double horiz = v.horizontalDistance();
               float targetFake = (float)(-Math.toDegrees(Math.atan2(v.y - 0.06, horiz)));
               float targetReal = (float)(-Math.toDegrees(Math.atan2(v.y, horiz)));
               float diffFake = Mth.wrapDegrees(targetFake - this.getXRot());
               float diffReal = Mth.wrapDegrees(targetReal - this.getXRot());
               this.setXRot(this.getXRot() - 0.01F * (diffFake - diffReal));
            }
         }
      }
   }

   private EngineInfo buildEngineCache(EngineType type) {
      JsonObject engineInfo = this.computed().getEngineInfo();

      try {
         return (EngineInfo)(switch (type) {
            case WHEEL -> (Wheel)DataLoader.GSON.fromJson(engineInfo, Wheel.class);
            case TRACK -> (Track)DataLoader.GSON.fromJson(engineInfo, Track.class);
            case HELICOPTER -> {
               Helicopter heli = (Helicopter)DataLoader.GSON.fromJson(engineInfo, Helicopter.class);
               if (heli.getLiftSpeed() < 0.1F) {
                  heli.setLiftSpeed(1.0F);
               }

               yield heli;
            }
            case SHIP -> (Ship)DataLoader.GSON.fromJson(engineInfo, Ship.class);
            case AIRCRAFT -> this.applyAircraftTweaks((Aircraft)DataLoader.GSON.fromJson(engineInfo, Aircraft.class));
            case WHEELCHAIR -> (WheelChair)DataLoader.GSON.fromJson(engineInfo, WheelChair.class);
            case TOM6 -> (Tom6)DataLoader.GSON.fromJson(engineInfo, Tom6.class);
            default -> null;
         });
      } catch (Exception var4) {
         Mod.LOGGER.error("Failed to parse engine info for vehicle {}, {}", this, var4);
         return null;
      }
   }

   private void applyEngineCache(EngineType type, EngineInfo cache) {
      this.variableEngineCache = cache;
      this.currentEngineType = type;
      this.syncEngineMode(type);
      this.setEngineInfo(cache);
   }

   public void updateEngineCache(EngineType pEngineType) {
      if (this.currentEngineType == EngineType.HELICOPTER) {
         this.entityData.set(POWER, (Float)this.entityData.get(POWER) / 0.12F);
      }

      if (pEngineType == EngineType.HELICOPTER) {
         this.entityData.set(POWER, (Float)this.entityData.get(POWER) * 0.12F);
      }

      EngineInfo cache = this.buildEngineCache(pEngineType);
      if (cache != null) {
         this.applyEngineCache(pEngineType, cache);
      }
   }

   public void travel() {
      DefaultVehicleData computed = this.computed();
      EngineType engineType = computed.getEngineType();
      if (engineType != EngineType.EMPTY) {
         if (engineType == EngineType.FIXED) {
            this.fixedEngine();
         } else if (this.variableEngineCache == null) {
            EngineInfo cache = this.buildEngineCache(engineType);
            if (cache != null) {
               this.applyEngineCache(engineType, cache);
            }
         } else {
            if (this.level().isClientSide()) {
               EngineType synced = this.getCurrentEngineType();
               if (synced != null && synced != this.currentEngineType) {
                  EngineInfo cache = this.buildEngineCache(synced);
                  if (cache != null) {
                     this.applyEngineCache(synced, cache);
                  }
               }
            }

            if (this.getCurrentEngineType() == EngineType.HELICOPTER) {
               if (this.gearEquipped) {
                  this.tickHelicopterGear();
               }

               if (!this.getHoverMode()) {
                  this.setHoverMode(true);
               }
            }

            this.variableEngineCache.work(this);
            if (this.noGravityAndLiftInAircraftMode() && this.getCurrentEngineType() == EngineType.AIRCRAFT) {
               this.setDeltaMovement(this.getDeltaMovement().add(0.0, computed.getGravity(), 0.0));
            }

            if (this.cancelFakeNoseDropInAircraftMode()) {
               this.cancelFakeNoseDrop();
            }
         }
      }
   }

   public float getEngineSoundVolume() {
      EngineType engineType = this.currentEngineType;
      if (engineType != EngineType.EMPTY && engineType != EngineType.FIXED && engineType != null) {
         EngineInfo engineInfo = this.variableEngineCache;
         if (engineInfo == null) {
            return 0.0F;
         } else {
            return switch (engineType) {
               case TRACK -> org.joml.Math.max(Mth.abs((Float)this.entityData.get(POWER)), Mth.abs(1.4F * (Float)this.entityData.get(DELTA_ROT)))
                  * engineInfo.getEngineSoundVolume();
               case HELICOPTER -> this.entityData.get(POWER) / 0.12F * engineInfo.getEngineSoundVolume();
               default -> Mth.abs((Float)this.entityData.get(POWER)) * engineInfo.getEngineSoundVolume();
            };
         }
      } else {
         return 0.0F;
      }
   }
}
