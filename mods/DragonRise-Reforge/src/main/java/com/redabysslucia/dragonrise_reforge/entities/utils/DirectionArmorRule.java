package com.redabysslucia.dragonrise_reforge.entities.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;

public final class DirectionArmorRule {
   private static final Pattern ANGLE_PATTERN = Pattern.compile("getSourceAngle\\s*\\(\\s*source\\s*,\\s*(-?\\d+(?:\\.\\d*)?)\\s*\\)");
   private static final Pattern HEALTH_GATE_PATTERN = Pattern.compile(
      "getHealth\\s*\\(\\s*\\)\\s*([<>]=?)\\s*(-?\\d+(?:\\.\\d*)?)\\s*\\?\\s*(-?\\d+(?:\\.\\d*)?)\\s*:\\s*(-?\\d+(?:\\.\\d*)?)"
   );
   public final String raw;
   public final float angleFactor;
   public final boolean hasHealthGate;
   public final String healthOperator;
   private final float healthThreshold;
   private final float healthTrue;
   private final float healthFalse;

   private DirectionArmorRule(
      String raw, float angleFactor, boolean hasHealthGate, String healthOperator, float healthThreshold, float healthTrue, float healthFalse
   ) {
      this.raw = raw;
      this.angleFactor = angleFactor;
      this.hasHealthGate = hasHealthGate;
      this.healthOperator = healthOperator;
      this.healthThreshold = healthThreshold;
      this.healthTrue = healthTrue;
      this.healthFalse = healthFalse;
   }

   @Nullable
   public static DirectionArmorRule parse(String script) {
      if (script == null) {
         return null;
      } else {
         String text = script.trim();
         if (text.startsWith("$")) {
            text = text.substring(1);
         }

         Matcher angle = ANGLE_PATTERN.matcher(text);
         if (!angle.find()) {
            return null;
         } else {
            float factor;
            try {
               factor = Float.parseFloat(angle.group(1));
            } catch (NumberFormatException var7) {
               return null;
            }

            Matcher gate = HEALTH_GATE_PATTERN.matcher(text);
            if (gate.find()) {
               try {
                  return new DirectionArmorRule(
                     script, factor, true, gate.group(1), Float.parseFloat(gate.group(2)), Float.parseFloat(gate.group(3)), Float.parseFloat(gate.group(4))
                  );
               } catch (NumberFormatException var6) {
                  return new DirectionArmorRule(script, factor, false, "", 0.0F, 0.0F, 0.0F);
               }
            } else {
               return new DirectionArmorRule(script, factor, false, "", 0.0F, 0.0F, 0.0F);
            }
         }
      }
   }

   public float apply(float dot, float health) {
      float result = Math.max(1.0F - this.angleFactor * dot, 0.5F);
      if (this.hasHealthGate) {
         result *= this.compare(health) ? this.healthTrue : this.healthFalse;
      }

      return result;
   }

   private boolean compare(float health) {
      String var2 = this.healthOperator;
      switch (var2) {
         case ">":
            return health > this.healthThreshold;
         case ">=":
            return health >= this.healthThreshold;
         case "<":
            return health < this.healthThreshold;
         case "<=":
            return health <= this.healthThreshold;
         default:
            return false;
      }
   }

   @Override
   public String toString() {
      return "DirectionArmorRule{m="
         + this.angleFactor
         + (this.hasHealthGate ? ", gate=health " + this.healthOperator + " " + this.healthThreshold + " ? " + this.healthTrue + " : " + this.healthFalse : "")
         + ", raw=\""
         + this.raw
         + "\"}";
   }
}
