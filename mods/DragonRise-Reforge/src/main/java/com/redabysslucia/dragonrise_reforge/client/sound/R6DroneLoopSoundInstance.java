package com.redabysslucia.dragonrise_reforge.client.sound;

import com.redabysslucia.dragonrise_reforge.entities.special.R6DroneEntity;
import com.redabysslucia.dragonrise_reforge.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class R6DroneLoopSoundInstance extends AbstractTickableSoundInstance {
   private final R6DroneEntity drone;
   private final Minecraft client;
   private final boolean fast;

   public R6DroneLoopSoundInstance(R6DroneEntity drone, Minecraft client, boolean fast) {
      super(fast ? (SoundEvent)ModSounds.R6_DRONE_FAST.get() : (SoundEvent)ModSounds.R6_DRONE_MOVING.get(), SoundSource.PLAYERS, client.level.getRandom());
      this.drone = drone;
      this.client = client;
      this.fast = fast;
      this.looping = true;
      this.delay = 0;
      this.volume = 0.5F;
      this.pitch = 1.0F;
      this.x = drone.getX();
      this.y = drone.getY();
      this.z = drone.getZ();
   }

   public void tick() {
      if (this.drone.isRemoved()) {
         this.stop();
      } else {
         this.x = this.drone.getX();
         this.y = this.drone.getY();
         this.z = this.drone.getZ();
      }
   }

   public boolean isFast() {
      return this.fast;
   }
}
