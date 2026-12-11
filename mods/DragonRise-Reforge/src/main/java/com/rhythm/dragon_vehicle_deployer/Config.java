package com.rhythm.dragon_vehicle_deployer;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class Config {
   public static final Builder BUILDER = new Builder();
   public static final ModConfigSpec SPEC = BUILDER.build();
   public static final IntValue DEFAULT_SPAWN_INTERVAL = BUILDER.comment("Default auto-spawn interval in seconds for new deployers")
      .defineInRange("defaultSpawnInterval", 5, 5, 3600);
   public static final IntValue IDLE_CLEAR_TIMEOUT_SECONDS = BUILDER.comment(
         "Seconds of idle time after which a vehicle that has been occupied will be cleared and respawned. Set to 0 to disable."
      )
      .defineInRange("idleClearTimeoutSeconds", 300, 0, 36000);

   static {
      BUILDER.push("General");
      BUILDER.pop();
   }
}
