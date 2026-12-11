package com.redabysslucia.dragonrise_reforge.config;

import com.google.gson.annotations.SerializedName;
import java.util.HashMap;
import java.util.Map;

public class SupplyStationConfig {
   @SerializedName("Default")
   public SupplyStationConfig.ResupplyRule defaultRule = new SupplyStationConfig.ResupplyRule();
   @SerializedName("VehicleOverrides")
   public Map<String, SupplyStationConfig.ResupplyRule> vehicleOverrides = new HashMap<>();

   public SupplyStationConfig.ResupplyRule getRuleForVehicle(String vehicleId) {
      SupplyStationConfig.ResupplyRule override = this.vehicleOverrides.get(vehicleId);
      return override != null ? override : this.defaultRule;
   }

   public String getEffectiveBonusItem(SupplyStationConfig.ResupplyRule vehicleRule) {
      if (vehicleRule.bonusItem != null && !vehicleRule.bonusItem.isEmpty()) {
         return vehicleRule.bonusItem;
      } else {
         return vehicleRule != this.defaultRule && this.defaultRule.bonusItem != null && !this.defaultRule.bonusItem.isEmpty()
            ? this.defaultRule.bonusItem
            : "";
      }
   }

   public int getEffectiveBonusItemCount(SupplyStationConfig.ResupplyRule vehicleRule) {
      if (vehicleRule.bonusItem != null && !vehicleRule.bonusItem.isEmpty()) {
         return Math.max(1, vehicleRule.bonusItemCount);
      } else {
         return vehicleRule != this.defaultRule && this.defaultRule.bonusItem != null && !this.defaultRule.bonusItem.isEmpty()
            ? Math.max(1, this.defaultRule.bonusItemCount)
            : 0;
      }
   }

   public SupplyStationConfig.AmmoTypeRule getAmmoRule(SupplyStationConfig.ResupplyRule vehicleRule, String ammoKey) {
      SupplyStationConfig.AmmoTypeRule override = vehicleRule.ammoOverrides.get(ammoKey);
      if (override != null) {
         return override;
      } else {
         SupplyStationConfig.AmmoTypeRule defaultAmmoRule = new SupplyStationConfig.AmmoTypeRule();
         defaultAmmoRule.mode = vehicleRule.mode;
         defaultAmmoRule.fixedAmount = vehicleRule.fixedAmount;
         return defaultAmmoRule;
      }
   }

   public boolean isMagazineMode(SupplyStationConfig.ResupplyRule rule, String ammoKey) {
      SupplyStationConfig.AmmoTypeRule ammoRule = this.getAmmoRule(rule, ammoKey);
      return "MAGAZINE".equalsIgnoreCase(ammoRule.mode);
   }

   public boolean isPackageBasedMode(SupplyStationConfig.ResupplyRule rule, String ammoKey) {
      SupplyStationConfig.AmmoTypeRule ammoRule = this.getAmmoRule(rule, ammoKey);
      return "PACKAGE".equalsIgnoreCase(ammoRule.mode);
   }

   public static class AmmoTypeRule {
      @SerializedName("Mode")
      public String mode = "MAGAZINE";
      @SerializedName("FixedAmount")
      public int fixedAmount = 100;
      @SerializedName("CustomItem")
      public String customItem = "";
      @SerializedName("CustomItemCount")
      public int customItemCount = 1;
   }

   public static class ResupplyRule {
      @SerializedName("Mode")
      public String mode = "MAGAZINE";
      @SerializedName("FixedAmount")
      public int fixedAmount = 100;
      @SerializedName("HealPercent")
      public float healPercent = 50.0F;
      @SerializedName("BonusItem")
      public String bonusItem = "";
      @SerializedName("BonusItemCount")
      public int bonusItemCount = 1;
      @SerializedName("AmmoOverrides")
      public Map<String, SupplyStationConfig.AmmoTypeRule> ammoOverrides = new HashMap<>();
   }
}
