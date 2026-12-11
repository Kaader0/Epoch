package com.redabysslucia.dragonrise_reforge.client.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.redabysslucia.dragonrise_reforge.init.ModParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class SignalSmokeOption implements ParticleOptions {
   public static final MapCodec<SignalSmokeOption> CODEC = RecordCodecBuilder.mapCodec(
      inst -> inst.group(
            Codec.FLOAT.fieldOf("r").forGetter(o -> o.red), Codec.FLOAT.fieldOf("g").forGetter(o -> o.green), Codec.FLOAT.fieldOf("b").forGetter(o -> o.blue)
         )
         .apply(inst, SignalSmokeOption::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SignalSmokeOption> STREAM_CODEC = StreamCodec.of((buf, option) -> {
      buf.writeFloat(option.red);
      buf.writeFloat(option.green);
      buf.writeFloat(option.blue);
   }, buf -> new SignalSmokeOption(buf.readFloat(), buf.readFloat(), buf.readFloat()));
   private final float red;
   private final float green;
   private final float blue;

   public SignalSmokeOption(float red, float green, float blue) {
      this.red = red;
      this.green = green;
      this.blue = blue;
   }

   public float getRed() {
      return this.red;
   }

   public float getGreen() {
      return this.green;
   }

   public float getBlue() {
      return this.blue;
   }

   public ParticleType<?> getType() {
      return (ParticleType<?>)ModParticleTypes.SIGNAL_SMOKE.get();
   }
}
