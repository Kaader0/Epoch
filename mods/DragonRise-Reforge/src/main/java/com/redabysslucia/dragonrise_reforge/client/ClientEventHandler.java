package com.redabysslucia.dragonrise_reforge.client;

import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import com.redabysslucia.dragonrise_reforge.client.compat.DynamicLightsCompat;
import com.redabysslucia.dragonrise_reforge.client.overlay.M270BallisticOverlay;
import com.redabysslucia.dragonrise_reforge.client.overlay.SupplyProgressOverlay;
import com.redabysslucia.dragonrise_reforge.client.overlay.VehicleBackgroundOverlay;
import com.redabysslucia.dragonrise_reforge.client.particle.SignalSmokeParticle;
import com.redabysslucia.dragonrise_reforge.init.ModParticleTypes;
import com.redabysslucia.dragonrise_reforge.resource.model.ArmorModelReloadListener;
import com.redabysslucia.dragonrise_reforge.resource.model.BlockModelReloadListener;
import com.redabysslucia.dragonrise_reforge.resource.model.EntityModelReloadListener;
import com.redabysslucia.dragonrise_reforge.resource.model.ItemModelReloadListener;
import com.redabysslucia.dragonrise_reforge.resource.model.ProjectileModelReloadListener;
import com.redabysslucia.dragonrise_reforge.resource.model.VehicleLODModelReloadListener;
import com.redabysslucia.dragonrise_reforge.resource.model.VehicleModelReloadListener;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "dragonrise_reforge", bus = Bus.MOD, value = Dist.CLIENT)
public class ClientEventHandler {
   @SubscribeEvent
   public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)ModParticleTypes.SIGNAL_SMOKE.get(), SignalSmokeParticle.Provider::new);
   }

   @SubscribeEvent
   public static void registerStarShellDynamicLight(FMLClientSetupEvent event) {
      if (!DynamicLightsCompat.isLoaded()) {
         Dragonrise_reforge.LOGGER
            .info("Dragonrise: dynamic lights ({}) not installed — star shell lighting disabled (soft dependency)", "sodiumdynamiclights");
      } else {
         event.enqueueWork(DynamicLightsCompat::registerStarShellHandler);
         Dragonrise_reforge.LOGGER.info("Dragonrise: star shell registered as dynamic light source");
      }
   }

   @SubscribeEvent
   public static void registerGuiLayers(RegisterGuiLayersEvent event) {
      event.registerBelowAll(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "vehicle_background"), new VehicleBackgroundOverlay());
      event.registerBelowAll(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "supply_progress"), new SupplyProgressOverlay());
      event.registerBelowAll(ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", "m270_ballistic"), new M270BallisticOverlay());
      Dragonrise_reforge.LOGGER.info("Dragonrise gui layers registered");
   }

   @SubscribeEvent
   public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener(VehicleModelReloadListener.INSTANCE);
      event.registerReloadListener(VehicleLODModelReloadListener.INSTANCE);
      event.registerReloadListener(ArmorModelReloadListener.INSTANCE);
      event.registerReloadListener(EntityModelReloadListener.INSTANCE);
      event.registerReloadListener(ItemModelReloadListener.INSTANCE);
      event.registerReloadListener(ProjectileModelReloadListener.INSTANCE);
      event.registerReloadListener(BlockModelReloadListener.INSTANCE);
      Dragonrise_reforge.LOGGER.info("Dragonrise SBM model reload listeners registered");
   }
}
