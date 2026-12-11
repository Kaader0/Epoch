package com.redabysslucia.dragonrise_reforge.client.event;

import com.redabysslucia.dragonrise_reforge.client.compat.DynamicLightsCompat;
import com.redabysslucia.dragonrise_reforge.entities.special.StarShellEntity;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent.Pre;

@EventBusSubscriber(modid = "dragonrise_reforge", value = Dist.CLIENT)
public class StarShellLightManager {
   private static final int XZ_RADIUS = 4;
   private static final int PER_TICK = 160;
   private static final Map<Integer, StarShellLightManager.Tracked> TRACKED = new HashMap<>();
   private static final Deque<Long> PENDING = new ArrayDeque<>();

   @SubscribeEvent
   public static void onRenderTick(Pre event) {
      if (DynamicLightsCompat.isLoaded()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null && mc.levelRenderer != null) {
            Set<Integer> seen = new HashSet<>();

            for (Entity entity : mc.level.entitiesForRendering()) {
               if (entity instanceof StarShellEntity shell) {
                  int id = shell.getId();
                  seen.add(id);
                  int sx = SectionPos.blockToSectionCoord(shell.getX());
                  int sy = SectionPos.blockToSectionCoord(shell.getY());
                  int sz = SectionPos.blockToSectionCoord(shell.getZ());
                  boolean hovering = shell.isHovering();
                  StarShellLightManager.Tracked t = TRACKED.get(id);
                  if (t == null) {
                     t = new StarShellLightManager.Tracked(shell);
                     TRACKED.put(id, t);
                     t.sx = sx;
                     t.sy = sy;
                     t.sz = sz;
                     t.hovering = hovering;
                     if (hovering) {
                        requestRefresh(sx, sy, sz);
                     }
                  } else if (!t.hovering && hovering) {
                     requestRefresh(sx, sy, sz);
                     t.hovering = true;
                  } else if (t.sx != sx || t.sy != sy || t.sz != sz) {
                     t.sx = sx;
                     t.sy = sy;
                     t.sz = sz;
                  }
               }
            }

            Iterator<Entry<Integer, StarShellLightManager.Tracked>> it = TRACKED.entrySet().iterator();

            while (it.hasNext()) {
               Entry<Integer, StarShellLightManager.Tracked> e = it.next();
               if (!seen.contains(e.getKey())) {
                  StarShellLightManager.Tracked t = e.getValue();
                  if (t.hovering) {
                     DynamicLightsCompat.removeLightSource(t.entity);
                     requestRefresh(t.sx, t.sy, t.sz);
                  }

                  it.remove();
               }
            }

            if (!PENDING.isEmpty()) {
               SodiumWorldRenderer swr = SodiumWorldRenderer.instanceNullable();
               if (swr != null) {
                  int n = Math.min(160, PENDING.size());

                  for (int i = 0; i < n; i++) {
                     long sec = PENDING.poll();
                     swr.scheduleRebuildForChunk(BlockPos.getX(sec), BlockPos.getY(sec), BlockPos.getZ(sec), true);
                  }
               }
            }
         }
      }
   }

   private static void requestRefresh(int sx, int sy, int sz) {
      enqueue(sx, sy, sz);
   }

   private static void enqueue(int sx, int sy, int sz) {
      if (PENDING.size() > 20000) {
         PENDING.clear();
      }

      int yMin = sy - 5;
      int yMax = sy + 1;

      for (int ring = 0; ring <= 4; ring++) {
         for (int dx = -ring; dx <= ring; dx++) {
            for (int dz = -ring; dz <= ring; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == ring) {
                  for (int y = yMin; y <= yMax; y++) {
                     PENDING.add(BlockPos.asLong(sx + dx, y, sz + dz));
                  }
               }
            }
         }
      }
   }

   private static final class Tracked {
      int sx;
      int sy;
      int sz;
      boolean hovering;
      final StarShellEntity entity;

      Tracked(StarShellEntity entity) {
         this.entity = entity;
      }
   }
}
