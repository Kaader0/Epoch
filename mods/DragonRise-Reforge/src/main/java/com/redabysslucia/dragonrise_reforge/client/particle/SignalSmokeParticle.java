package com.redabysslucia.dragonrise_reforge.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class SignalSmokeParticle extends TextureSheetParticle {
   private final SpriteSet sprites;
   private float baseScale;

   protected SignalSmokeParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, float r, float g, float b, SpriteSet sprites) {
      super(level, x, y, z);
      this.sprites = sprites;
      this.xd = (this.random.nextDouble() - 0.5) * 0.06;
      this.yd = Math.abs(yd) > 0.01 ? yd * 0.8 : 0.25;
      this.zd = (this.random.nextDouble() - 0.5) * 0.06;
      this.gravity = 0.0F;
      this.lifetime = 100 + this.random.nextInt(60);
      this.quadSize = 0.35F + this.random.nextFloat() * 0.3F;
      this.baseScale = this.quadSize;
      this.setSpriteFromAge(sprites);
      this.setAlpha(0.85F);
      this.rCol = r;
      this.gCol = g;
      this.bCol = b;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.yd += 0.004;
         this.xd *= 0.96;
         this.zd *= 0.96;
         this.move(this.xd, this.yd, this.zd);
         this.quadSize = this.baseScale * (1.0F + this.age * 0.02F);
         this.setSpriteFromAge(this.sprites);
         if (this.age > this.lifetime - 20) {
            this.setAlpha(this.alpha * 0.94F);
         }
      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static class Provider implements ParticleProvider<SignalSmokeOption> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SignalSmokeOption type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
         return new SignalSmokeParticle(level, x, y, z, xd, yd, zd, type.getRed(), type.getGreen(), type.getBlue(), this.sprites);
      }
   }
}
