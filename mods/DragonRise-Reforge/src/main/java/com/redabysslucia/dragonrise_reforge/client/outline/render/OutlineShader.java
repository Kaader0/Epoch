package com.redabysslucia.dragonrise_reforge.client.outline.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.lwjgl.opengl.GL20;

public class OutlineShader implements AutoCloseable {
   private int programId;
   private int vertexShaderId;
   private int fragmentShaderId;
   private Map<String, Integer> uniformLocations = new HashMap<>();
   private Map<String, Integer> textureUnits = new HashMap<>();
   private int nextTextureUnit = 0;

   public OutlineShader(String name) throws IOException {
      this(name, "sobel");
   }

   public OutlineShader(String fragmentName, String vertexName) throws IOException {
      System.out.println("[OutlineShader] Loading shader: " + fragmentName + " (vertex: " + vertexName + ")");
      String vertexSource = this.loadShaderSource("shaders/outline/" + vertexName + ".vsh");
      System.out.println("[OutlineShader] Loaded vertex shader: " + vertexName + " (" + vertexSource.length() + " chars)");
      String fragmentSource = this.loadShaderSource("shaders/outline/" + fragmentName + ".fsh");
      System.out.println("[OutlineShader] Loaded fragment shader: " + fragmentName + " (" + fragmentSource.length() + " chars)");
      this.compile(vertexSource, fragmentSource);
      System.out.println("[OutlineShader] Compiled shader: " + fragmentName);
   }

   private String loadShaderSource(String path) throws IOException {
      ResourceLocation location = ResourceLocation.fromNamespaceAndPath("dragonrise_reforge", path);
      Resource resource = (Resource)Minecraft.getInstance().getResourceManager().getResource(location).orElseThrow();

      String var5;
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.open(), StandardCharsets.UTF_8))) {
         var5 = reader.lines().collect(Collectors.joining("\n"));
      }

      return var5;
   }

   private void compile(String vertexSource, String fragmentSource) {
      RenderSystem.assertOnRenderThreadOrInit();
      this.vertexShaderId = GL20.glCreateShader(35633);
      GL20.glShaderSource(this.vertexShaderId, vertexSource);
      GL20.glCompileShader(this.vertexShaderId);
      if (GL20.glGetShaderi(this.vertexShaderId, 35713) == 0) {
         String log = GL20.glGetShaderInfoLog(this.vertexShaderId);
         throw new RuntimeException("Failed to compile vertex shader:\n" + log);
      } else {
         this.fragmentShaderId = GL20.glCreateShader(35632);
         GL20.glShaderSource(this.fragmentShaderId, fragmentSource);
         GL20.glCompileShader(this.fragmentShaderId);
         if (GL20.glGetShaderi(this.fragmentShaderId, 35713) == 0) {
            String log = GL20.glGetShaderInfoLog(this.fragmentShaderId);
            throw new RuntimeException("Failed to compile fragment shader:\n" + log);
         } else {
            this.programId = GL20.glCreateProgram();
            GL20.glAttachShader(this.programId, this.vertexShaderId);
            GL20.glAttachShader(this.programId, this.fragmentShaderId);
            GL20.glBindAttribLocation(this.programId, 0, "Position");
            GL20.glBindAttribLocation(this.programId, 1, "TexCoord");
            GL20.glBindAttribLocation(this.programId, 1, "TexCoord0");
            GL20.glLinkProgram(this.programId);
            if (GL20.glGetProgrami(this.programId, 35714) == 0) {
               String log = GL20.glGetProgramInfoLog(this.programId);
               throw new RuntimeException("Failed to link shader program:\n" + log);
            }
         }
      }
   }

   public void use() {
      RenderSystem.assertOnRenderThreadOrInit();
      GL20.glUseProgram(this.programId);
   }

   public void setUniform(String name, float value) {
      int location = this.getUniformLocation(name);
      if (location != -1) {
         GL20.glUniform1f(location, value);
      }
   }

   public void setUniform(String name, int value) {
      int location = this.getUniformLocation(name);
      if (location != -1) {
         GL20.glUniform1i(location, value);
      }
   }

   public void setUniform(String name, float v1, float v2) {
      int location = this.getUniformLocation(name);
      if (location != -1) {
         GL20.glUniform2f(location, v1, v2);
      }
   }

   public void setUniform(String name, float v1, float v2, float v3) {
      int location = this.getUniformLocation(name);
      if (location != -1) {
         GL20.glUniform3f(location, v1, v2, v3);
      }
   }

   public void setUniform(String name, float v1, float v2, float v3, float v4) {
      int location = this.getUniformLocation(name);
      if (location != -1) {
         GL20.glUniform4f(location, v1, v2, v3, v4);
      }
   }

   public void setTexture(String name, int textureId) {
      int unit = this.textureUnits.computeIfAbsent(name, k -> this.nextTextureUnit++);
      int location = this.getUniformLocation(name);
      if (location != -1) {
         RenderSystem.activeTexture(33984 + unit);
         GlStateManager._bindTexture(textureId);
         GL20.glUniform1i(location, unit);
      }
   }

   private int getUniformLocation(String name) {
      return this.uniformLocations.computeIfAbsent(name, n -> GL20.glGetUniformLocation(this.programId, n));
   }

   @Override
   public void close() {
      RenderSystem.assertOnRenderThreadOrInit();
      if (this.programId != 0) {
         GL20.glDeleteProgram(this.programId);
         this.programId = 0;
      }

      if (this.vertexShaderId != 0) {
         GL20.glDeleteShader(this.vertexShaderId);
         this.vertexShaderId = 0;
      }

      if (this.fragmentShaderId != 0) {
         GL20.glDeleteShader(this.fragmentShaderId);
         this.fragmentShaderId = 0;
      }

      this.uniformLocations.clear();
      this.textureUnits.clear();
   }
}
