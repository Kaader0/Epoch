package com.redabysslucia.dragonrise_reforge.events;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.redabysslucia.dragonrise_reforge.Dragonrise_reforge;
import com.redabysslucia.dragonrise_reforge.entities.projectile.GuidedBombEntity;
import com.redabysslucia.dragonrise_reforge.entities.utils.SyncCameraVehicle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RenderFrameEvent.Pre;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;

@EventBusSubscriber(bus = Bus.GAME, value = Dist.CLIENT)
public class ClientEvent {
   private static float lastSyncCameraYRot = 0.0F;
   private static float lastSyncCameraXRot = 0.0F;
   private static boolean isFirstSyncCameraFrame = true;
   private static final ResourceLocation BOMB_RING = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/crosshair/rex_circle.png");
   private static final ResourceLocation BOMB_LOCK_FRAME = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/frame/frame_lock.png");
   private static final List<GuidedBombEntity> bombsInWorld = new ArrayList<>();
   private static int scanCooldown = 0;
   private static final int SCAN_INTERVAL = 20;
   private static final double SCAN_RANGE = 512.0;
   private static final Set<UUID> ownBombUuids = new HashSet<>();
   private static final Logger LOGGER = Dragonrise_reforge.LOGGER;
   private static int debugFrame = 0;

   public static void onOwnBombMessage(UUID bombUuid) {
      ownBombUuids.add(bombUuid);
   }

   @SubscribeEvent
   public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
      if (event.getLevel().isClientSide() && event.getEntity() instanceof GuidedBombEntity bomb) {
         LOGGER.info("[BombHud] client join: bomb {} at {}", bomb.getUUID(), bomb.position());
         if (!bombsInWorld.contains(bomb)) {
            bombsInWorld.add(bomb);
         }
      }
   }

   private static void refreshBombList(Player player) {
      if (--scanCooldown <= 0) {
         scanCooldown = 20;
         Vec3 c = player.position();
         List<GuidedBombEntity> found = player.level()
            .getEntitiesOfClass(GuidedBombEntity.class, new AABB(c.x - 512.0, c.y - 512.0, c.z - 512.0, c.x + 512.0, c.y + 512.0, c.z + 512.0), Entity::isAlive);
         if (!found.isEmpty()) {
            LOGGER.info("[BombHud] scan found {} bomb(s)", found.size());

            for (GuidedBombEntity b : found) {
               if (!bombsInWorld.contains(b)) {
                  bombsInWorld.add(b);
               }
            }
         }

         bombsInWorld.removeIf(bx -> bx.isRemoved() || bx.level() != player.level());
      }
   }

   private static boolean isOwnBomb(GuidedBombEntity bomb, Player player) {
      boolean removed = bomb.isRemoved();
      boolean sameLevel = bomb.level() == player.level();
      boolean own = ownBombUuids.contains(bomb.getUUID());
      if (!own) {
         own = bomb.getOwner() == player;
      }

      if (++debugFrame % 400 == 0) {
         LOGGER.info(
            "[BombHud] isOwnBomb removed={} sameLevel={} own={} uuid={} knownUuids={}",
            new Object[]{removed, sameLevel, own, bomb.getUUID(), ownBombUuids.size()}
         );
      }

      return !removed && sameLevel && own;
   }

   private static Vec3 projectWorldToScreen(Vec3 worldPos, float partialTick) {
      Minecraft mc = Minecraft.getInstance();
      Camera camera = mc.gameRenderer.getMainCamera();
      Vec3 camPos = camera.getPosition();
      Vector3f look = camera.getLookVector();
      Vector3f up = camera.getUpVector();
      float fov;
      if (ClientEventHandler.zoomVehicle) {
         fov = (float)ClientEventHandler.currentFov;
         if (fov <= 0.0F) {
            fov = ((Integer)mc.options.fov().get()).intValue();
         }
      } else {
         fov = ((Integer)mc.options.fov().get()).intValue();
      }

      double aspect = (double)mc.getWindow().getScreenWidth() / mc.getWindow().getScreenHeight();
      Matrix4f view = new Matrix4f()
         .lookAt(
            new Vector3f((float)camPos.x, (float)camPos.y, (float)camPos.z),
            new Vector3f((float)camPos.x + look.x(), (float)camPos.y + look.y(), (float)camPos.z + look.z()),
            up
         );
      Matrix4f proj = new Matrix4f().perspective((float)Math.toRadians(fov), (float)aspect, 0.05F, 20000.0F);
      Matrix4f combined = new Matrix4f(proj).mul(view);
      Vector4f clip = combined.transform(new Vector4f((float)worldPos.x, (float)worldPos.y, (float)worldPos.z, 1.0F));
      float w = clip.w;
      float absW = Math.abs(w);
      if (absW < 1.0E-8F) {
         return null;
      } else {
         float ndcX = clip.x / absW;
         float ndcY = clip.y / absW;
         float depth = w <= 0.0F ? 2.0F : clip.z / w;
         return new Vec3(mc.getWindow().getGuiScaledWidth() * (0.5 + ndcX * 0.5), mc.getWindow().getGuiScaledHeight() * (0.5 - ndcY * 0.5), depth);
      }
   }

   @SubscribeEvent
   public static void onRenderGuiOverlayPost(Post event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null) {
         if (player.getVehicle() instanceof VehicleEntity vehicle) {
            GunData data = vehicle.getGunData(player);
            if (data != null) {
               if ("@AirBomb".equals(data.get(GunProp.CROSSHAIR))) {
                  if (ClientEventHandler.zoomVehicle) {
                     Vec3 bombO = ClientEventHandler.bombHitPosO;
                     Vec3 bombN = ClientEventHandler.bombHitPos;
                     if (!bombO.equals(Vec3.ZERO) || !bombN.equals(Vec3.ZERO)) {
                        float pt = event.getPartialTick().getRealtimeDeltaTicks();
                        Vec3 pos = new Vec3(Mth.lerp(pt, bombO.x, bombN.x), Mth.lerp(pt, bombO.y, bombN.y), Mth.lerp(pt, bombO.z, bombN.z));
                        Vec3 p = projectWorldToScreen(pos, pt);
                        if (p != null) {
                           if (!(p.z >= 1.0)) {
                              float x = (float)p.x;
                              float y = (float)p.y;
                              if (!(x < -40.0F)
                                 && !(x > mc.getWindow().getGuiScaledWidth() + 40)
                                 && !(y < -40.0F)
                                 && !(y > mc.getWindow().getGuiScaledHeight() + 40)) {
                                 RenderSystem.disableDepthTest();
                                 RenderSystem.depthMask(false);
                                 RenderSystem.enableBlend();
                                 RenderSystem.setShader(GameRenderer::getPositionTexShader);
                                 RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                                 RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                                 RenderHelper.preciseBlit(event.getGuiGraphics(), BOMB_RING, x - 12.0F, y - 12.0F, 0.0F, 0.0F, 24.0F, 24.0F, 24.0F, 24.0F);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRenderBombLockFrame(Post event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && player.level() != null) {
         if (player.getVehicle() instanceof VehicleEntity) {
            refreshBombList(player);
            if (!bombsInWorld.isEmpty()) {
               float pt = event.getPartialTick().getRealtimeDeltaTicks();
               double cx = mc.getWindow().getGuiScaledWidth() / 2.0;
               double cy = mc.getWindow().getGuiScaledHeight() / 2.0;
               double margin = 30.0;

               for (GuidedBombEntity bomb : bombsInWorld) {
                  if (isOwnBomb(bomb, player) && bomb.isLocked()) {
                     Vec3 target = bomb.getTargetPos();
                     if (target != null) {
                        Vec3 p = projectWorldToScreen(target, pt);
                        if (p != null) {
                           double dx = p.x - cx;
                           double dy = p.y - cy;
                           double len = Math.sqrt(dx * dx + dy * dy);
                           if (!(len < 1.0E-6)) {
                              double scale = Math.min((cx - 30.0) / Math.abs(dx), (cy - 30.0) / Math.abs(dy));
                              if (scale > 1.0) {
                                 scale = 1.0;
                              }

                              float fx = (float)(cx + dx * scale);
                              float fy = (float)(cy + dy * scale);
                              RenderSystem.disableDepthTest();
                              RenderSystem.depthMask(false);
                              RenderSystem.enableBlend();
                              RenderSystem.setShader(GameRenderer::getPositionTexShader);
                              RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                              RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                              event.getGuiGraphics().blit(BOMB_LOCK_FRAME, (int)(fx - 12.0F), (int)(fy - 12.0F), 0.0F, 0.0F, 24, 24, 24, 24);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRenderFrame(Pre event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null) {
         if (player.getVehicle() instanceof SyncCameraVehicle vehicle) {
            float partialTicks = event.getPartialTick().getRealtimeDeltaTicks();
            float prevYRot = vehicle.yRotO;
            float currYRot = vehicle.getYRot();
            float prevXRot = vehicle.xRotO;
            float currXRot = vehicle.getXRot();
            float interpolatedYRot = Mth.lerp(partialTicks, prevYRot, currYRot);
            float interpolatedXRot = Mth.lerp(partialTicks, prevXRot, currXRot);
            if (isFirstSyncCameraFrame) {
               lastSyncCameraYRot = interpolatedYRot;
               lastSyncCameraXRot = interpolatedXRot;
               isFirstSyncCameraFrame = false;
               return;
            }

            float yRotDelta = interpolatedYRot - lastSyncCameraYRot;
            float xRotDelta = interpolatedXRot - lastSyncCameraXRot;
            yRotDelta = Mth.wrapDegrees(yRotDelta);
            player.setYHeadRot(player.getYHeadRot() + yRotDelta);
            player.setYRot(player.getYRot() + yRotDelta);
            player.setXRot(player.getXRot() + xRotDelta);
            lastSyncCameraYRot = interpolatedYRot;
            lastSyncCameraXRot = interpolatedXRot;
         } else {
            isFirstSyncCameraFrame = true;
         }
      }
   }
}
