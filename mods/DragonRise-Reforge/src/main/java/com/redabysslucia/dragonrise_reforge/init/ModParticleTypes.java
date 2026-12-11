package com.redabysslucia.dragonrise_reforge.init;

import com.mojang.serialization.MapCodec;
import com.redabysslucia.dragonrise_reforge.client.particle.SignalSmokeOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticleTypes {
   public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, "dragonrise_reforge");
   public static final DeferredHolder<ParticleType<?>, ParticleType<SignalSmokeOption>> SIGNAL_SMOKE = REGISTRY.register(
      "signal_smoke", () -> new ParticleType<SignalSmokeOption>(true) {
         public MapCodec<SignalSmokeOption> codec() {
            return SignalSmokeOption.CODEC;
         }

         public StreamCodec<? super RegistryFriendlyByteBuf, SignalSmokeOption> streamCodec() {
            return SignalSmokeOption.STREAM_CODEC;
         }
      }
   );
}
