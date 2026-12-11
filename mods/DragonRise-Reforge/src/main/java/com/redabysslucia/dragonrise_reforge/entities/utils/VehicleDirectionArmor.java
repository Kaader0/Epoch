package com.redabysslucia.dragonrise_reforge.entities.utils;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public final class VehicleDirectionArmor {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static volatile Map<String, List<DirectionArmorRule>> rules = Map.of();

   private VehicleDirectionArmor() {
   }

   public static void setRules(Map<String, List<DirectionArmorRule>> loaded) {
      rules = loaded;
   }

   public static int vehicleCount() {
      return rules.size();
   }

   public static int ruleCount() {
      return rules.values().stream().mapToInt(List::size).sum();
   }

   public static float apply(VehicleEntity vehicle, DamageSource source, float amount) {
      if (amount <= 0.0F) {
         return amount;
      } else {
         Map<String, List<DirectionArmorRule>> snapshot = rules;
         if (snapshot.isEmpty()) {
            return amount;
         } else {
            EntityType<?> type = vehicle.getType();
            if (type == null) {
               return amount;
            } else {
               List<DirectionArmorRule> list = snapshot.get(EntityType.getKey(type).toString());
               if (list != null && !list.isEmpty()) {
                  Entity attacker = source.getEntity() != null ? source.getEntity() : source.getDirectEntity();
                  if (attacker == null) {
                     return amount;
                  } else {
                     Vec3 toAttacker = new Vec3(vehicle.getX(), vehicle.getY() + vehicle.getBbHeight() / 2.0, vehicle.getZ()).vectorTo(attacker.position());
                     if (toAttacker.lengthSqr() < 1.0E-6) {
                        return amount;
                     } else {
                        float dot = (float)toAttacker.normalize().dot(vehicle.getViewVector(1.0F));
                        float multiplier = 1.0F;

                        for (DirectionArmorRule rule : list) {
                           multiplier *= rule.apply(dot, vehicle.getHealth());
                        }

                        if (multiplier == 1.0F) {
                           return amount;
                        } else {
                           float result = amount * multiplier;
                           if (LOGGER.isDebugEnabled()) {
                              LOGGER.debug("方向抗性 {}：dot={} 倍率={} {} -> {}", new Object[]{EntityType.getKey(type), dot, multiplier, amount, result});
                           }

                           return result;
                        }
                     }
                  }
               } else {
                  return amount;
               }
            }
         }
      }
   }
}
