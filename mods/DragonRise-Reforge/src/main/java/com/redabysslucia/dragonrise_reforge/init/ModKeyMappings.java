package com.redabysslucia.dragonrise_reforge.init;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BiConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
public enum ModKeyMappings {
   ENGINE_CHANGE_MODE_TOGGLE("enginechangekey", 86, "Toggle Engine Change Mode");

   private final String description;
   private final String translation;
   private final int key;
   private final boolean modifiable;
   private KeyMapping keybind;

   private ModKeyMappings(int defaultKey) {
      this("", defaultKey, "");
   }

   private ModKeyMappings(String description, int defaultKey, String translation) {
      this.description = "dragonrise_reforge.keyinfo." + description;
      this.key = defaultKey;
      this.modifiable = !description.isEmpty();
      this.translation = translation;
   }

   public static void provideLang(BiConsumer<String, String> consumer) {
      for (ModKeyMappings key : values()) {
         if (key.modifiable) {
            consumer.accept(key.description, key.translation);
         }
      }
   }

   @SubscribeEvent
   public static void register(RegisterKeyMappingsEvent event) {
      for (ModKeyMappings key : values()) {
         key.keybind = new KeyMapping(key.description, key.key, "dragonrise_reforge");
         if (key.modifiable) {
            event.register(key.keybind);
         }
      }
   }

   public static boolean isKeyDown(int key) {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key);
   }

   public static boolean isMouseButtonDown(int button) {
      return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), button) == 1;
   }

   public static boolean ctrlDown() {
      return Screen.hasControlDown();
   }

   public static boolean shiftDown() {
      return Screen.hasShiftDown();
   }

   public static boolean altDown() {
      return Screen.hasAltDown();
   }

   public KeyMapping getKeybind() {
      return this.keybind;
   }

   public boolean isClicked() {
      return this.keybind.consumeClick();
   }

   public boolean isPressed() {
      return !this.modifiable ? isKeyDown(this.key) : this.keybind.isDown();
   }

   public String getBoundKey() {
      return this.keybind.getTranslatedKeyMessage().getString().toUpperCase();
   }

   public int getBoundCode() {
      return this.keybind.getKey().getValue();
   }
}
