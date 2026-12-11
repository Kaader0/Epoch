package com.redabysslucia.dragonrise_reforge.datagen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class GeoOBBDataProvider implements DataProvider {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final PackOutput output;
   private final ExistingFileHelper existingFileHelper;

   public GeoOBBDataProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
      this.output = output;
      this.existingFileHelper = existingFileHelper;
   }

   public CompletableFuture<?> run(CachedOutput pOutput) {
      return CompletableFuture.runAsync(() -> {
         try {
            String workingDir = System.getProperty("user.dir").replace("\\run-data", "").replace("/run-data", "");
            Path geoPath = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/geo");
            Path bedrockPath = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/models/bedrock/vehicle");
            Path dragonriseOutputPath = Path.of(workingDir).resolve("src/main/resources/data/dragonrise_reforge/sbw/vehicles");
            Path superbwarfareOutputPath = Path.of(workingDir).resolve("src/main/resources/assets/superbwarfare/sbw/vehicles");
            Path dragonriseAssetOutputPath = Path.of(workingDir).resolve("src/main/resources/assets/dragonrise_reforge/sbw/vehicles");
            if (Files.exists(geoPath) || Files.exists(bedrockPath)) {
               Set<Path> inputFiles = new LinkedHashSet<>();
               if (Files.exists(geoPath)) {
                  try (DirectoryStream<Path> stream = Files.newDirectoryStream(geoPath, "*.geo.json")) {
                     for (Path p : stream) {
                        inputFiles.add(p);
                     }
                  }
               }

               if (Files.exists(bedrockPath)) {
                  try (DirectoryStream<Path> stream = Files.newDirectoryStream(bedrockPath, "*.geo.json")) {
                     for (Path p : stream) {
                        boolean duplicate = inputFiles.stream().anyMatch(ex -> ex.getFileName().equals(p.getFileName()));
                        if (!duplicate) {
                           inputFiles.add(p);
                        }
                     }
                  }
               }

               for (Path geoFile : inputFiles) {
                  this.processGeoFile(geoFile, dragonriseOutputPath, superbwarfareOutputPath, dragonriseAssetOutputPath);
               }
            }
         } catch (Exception var16) {
            throw new RuntimeException("Failed to process geo files", var16);
         }
      });
   }

   private void processGeoFile(Path geoFile, Path dragonriseOutputPath, Path superbwarfareOutputPath, Path dragonriseAssetOutputPath) {
      String content;
      try {
         content = Files.readString(geoFile);
      } catch (Exception var39) {
         System.err.println("GeoOBBDataProvider: cannot read " + geoFile.getFileName() + ", skipped: " + var39.getMessage());
         return;
      }

      JsonObject geoJson;
      try {
         geoJson = JsonParser.parseString(content).getAsJsonObject();
      } catch (Exception var38) {
         System.err.println("GeoOBBDataProvider: malformed model " + geoFile.getFileName() + " (" + var38.getMessage() + "), skipped");
         return;
      }

      try {
         if (hasBuildUnderObb(geoJson)) {
            boolean hasSeatsPos1 = this.checkSeatsPos1(geoJson);
            boolean isAircraft = isAircraft(geoJson);
            double turretCustomPitch = this.extractTurretCustomPitch(geoJson);
            JsonArray turretPos = hasSeatsPos1 ? this.extractTurretPos(geoJson) : null;
            JsonArray barrelPos = hasSeatsPos1 ? this.extractBarrelPos(geoJson, turretPos, turretCustomPitch) : null;
            JsonArray obbList = this.extractOBBList(geoJson, turretPos, turretCustomPitch);
            Map<String, JsonArray> weaponPositions = this.extractWeaponPositions(geoJson, turretCustomPitch);
            Map<Integer, JsonArray> seatsPositions = this.extractSeatsPositions(geoJson);
            Map<Integer, Double> seatsOrientations = this.extractSeatsOrientations(geoJson);
            Map<Integer, JsonArray> seatsCameraPositions = this.extractSeatsCameraPositions(geoJson);
            List<JsonArray> terrainCompatPositions = this.extractTerrainCompatPositions(geoJson);
            JsonArray[] pwsChain = this.extractPassengerWeaponStationChain(geoJson, turretCustomPitch);
            String baseName = geoFile.getFileName().toString().replace(".geo.json", "");
            Path vehicleFile = dragonriseOutputPath.resolve(baseName + ".json");
            if (Files.exists(vehicleFile)) {
               try {
                  String vehicleContent = Files.readString(vehicleFile);
                  JsonObject existingVehicleJson = JsonParser.parseString(vehicleContent).getAsJsonObject();
                  if (existingVehicleJson.has("VehicleIcon")) {
                     String iconPath = "dragonrise_reforge:textures/vehicle_icon/" + baseName + "_icon.png";
                     existingVehicleJson.addProperty("VehicleIcon", iconPath);
                     Files.writeString(vehicleFile, compactJson(GSON.toJson(existingVehicleJson)));
                  }
               } catch (Exception var37) {
               }
            }

            boolean hasExtractableData = !obbList.isEmpty()
               || turretPos != null
               || barrelPos != null
               || !weaponPositions.isEmpty()
               || !seatsPositions.isEmpty()
               || !seatsCameraPositions.isEmpty()
               || !terrainCompatPositions.isEmpty()
               || isAircraft;
            if (hasExtractableData) {
               JsonObject vehicleJson;
               if (Files.exists(vehicleFile)) {
                  String vehicleContent = Files.readString(vehicleFile);
                  vehicleJson = JsonParser.parseString(vehicleContent).getAsJsonObject();
               } else {
                  vehicleJson = new JsonObject();
                  vehicleJson.addProperty("ID", "dragonrise_reforge:" + baseName);
               }

               if (!obbList.isEmpty()) {
                  vehicleJson.add("OBB", obbList);
               }

               if (hasSeatsPos1 && turretPos != null) {
                  vehicleJson.add("TurretPos", turretPos);
               }

               if (hasSeatsPos1 && barrelPos != null) {
                  vehicleJson.add("BarrelPos", barrelPos);
               }

               if (!weaponPositions.isEmpty() && vehicleJson.has("Weapons")) {
                  JsonObject weapons = vehicleJson.getAsJsonObject("Weapons");

                  for (Entry<String, JsonArray> entry : weaponPositions.entrySet()) {
                     String weaponName = entry.getKey();
                     JsonArray positions = entry.getValue();
                     if (weapons.has(weaponName)) {
                        JsonObject weapon = weapons.getAsJsonObject(weaponName);
                        JsonObject shootPos;
                        if (weapon.has("ShootPos")) {
                           shootPos = weapon.getAsJsonObject("ShootPos");
                        } else {
                           shootPos = new JsonObject();
                           weapon.add("ShootPos", shootPos);
                        }

                        String transform = shootPos.has("Transform") ? shootPos.get("Transform").getAsString() : "";
                        JsonArray adjustedPositions = new JsonArray();

                        for (JsonElement posElement : positions) {
                           JsonArray pos = posElement.getAsJsonArray();
                           JsonArray adjustedPos = new JsonArray();
                           adjustedPos.add(pos.get(0));
                           adjustedPos.add(pos.get(1));
                           adjustedPos.add(pos.get(2));
                           adjustedPositions.add(adjustedPos);
                        }

                        if (hasSeatsPos1 && !isAircraft) {
                           if ("Barrel".equals(transform) && barrelPos != null && turretPos != null) {
                              for (int i = 0; i < adjustedPositions.size(); i++) {
                                 JsonArray pos = adjustedPositions.get(i).getAsJsonArray();
                                 this.untiltAroundTurret(pos, turretPos, turretCustomPitch);
                                 this.relativizeToPivots(pos, turretPos, barrelPos);
                              }
                           } else if ("Turret".equals(transform) && turretPos != null) {
                              for (int i = 0; i < adjustedPositions.size(); i++) {
                                 JsonArray pos = adjustedPositions.get(i).getAsJsonArray();
                                 this.untiltAroundTurret(pos, turretPos, turretCustomPitch);
                                 this.relativizeToPivots(pos, turretPos);
                              }
                           }
                        }

                        shootPos.add("Positions", adjustedPositions);
                     }
                  }
               }

               if (isAircraft && vehicleJson.has("Weapons")) {
                  Map<String, JsonArray> dummyWeaponPositions = this.extractDummyWeaponPositions(geoJson, vehicleJson);
                  JsonObject weapons = vehicleJson.getAsJsonObject("Weapons");

                  for (Entry<String, JsonArray> entryx : dummyWeaponPositions.entrySet()) {
                     String weaponName = entryx.getKey();
                     if (weapons.has(weaponName)) {
                        JsonObject weaponx = weapons.getAsJsonObject(weaponName);
                        JsonObject shootPosx;
                        if (weaponx.has("ShootPos")) {
                           shootPosx = weaponx.getAsJsonObject("ShootPos");
                        } else {
                           shootPosx = new JsonObject();
                           weaponx.add("ShootPos", shootPosx);
                        }

                        shootPosx.add("Positions", (JsonElement)entryx.getValue());
                     }
                  }

                  Map<String, JsonArray> nacellePositions = this.extractNacellePositions(geoJson);

                  for (Entry<String, JsonArray> entryxx : nacellePositions.entrySet()) {
                     for (String target : "__ALL__".equals(entryxx.getKey()) ? new ArrayList(weapons.keySet()) : Collections.singletonList(entryxx.getKey())) {
                        if (weapons.has(target)) {
                           JsonObject weaponx = weapons.getAsJsonObject(target);
                           JsonObject shootPosx;
                           if (weaponx.has("ShootPos")) {
                              shootPosx = weaponx.getAsJsonObject("ShootPos");
                           } else {
                              shootPosx = new JsonObject();
                              weaponx.add("ShootPos", shootPosx);
                           }

                           if (weaponx.has("UseNacelleCamera") && weaponx.get("UseNacelleCamera").getAsBoolean() && entryxx.getValue().size() > 0) {
                              shootPosx.add("ViewPosition", entryxx.getValue().get(0).getAsJsonArray());
                           }
                        }
                     }
                  }
               }

               if (hasSeatsPos1 && !seatsPositions.isEmpty() && vehicleJson.has("Seats")) {
                  JsonElement seatsElement = vehicleJson.get("Seats");
                  if (seatsElement.isJsonArray()) {
                     JsonArray seats = seatsElement.getAsJsonArray();

                     for (int i = 0; i < seats.size(); i++) {
                        JsonObject seat = seats.get(i).getAsJsonObject();
                        int index = i + 1;
                        if (seatsPositions.containsKey(index)) {
                           JsonArray pos = seatsPositions.get(index);
                           String seatTransform = seat.has("Transform") ? seat.get("Transform").getAsString() : "";
                           seat.add(
                              "Position",
                              this.relativizeSeatPosition(
                                 pos, seatTransform, turretPos, barrelPos, pwsChain != null ? pwsChain[0] : null, pwsChain != null ? pwsChain[1] : null
                              )
                           );
                           if (seatsOrientations.containsKey(index)) {
                              seat.addProperty("Orientation", this.round(seatsOrientations.get(index), 1));
                           }
                        }

                        if (seatsCameraPositions.containsKey(index)) {
                           this.applyCameraPos(
                              seat,
                              index,
                              seatsPositions,
                              seatsCameraPositions,
                              turretPos,
                              barrelPos,
                              pwsChain != null ? pwsChain[0] : null,
                              pwsChain != null ? pwsChain[1] : null,
                              isAircraft
                           );
                        }
                     }
                  } else if (seatsElement.isJsonObject() && seatsPositions.containsKey(1)) {
                     JsonObject seatx = seatsElement.getAsJsonObject();
                     JsonArray pos = seatsPositions.get(1);
                     String seatTransform = seatx.has("Transform") ? seatx.get("Transform").getAsString() : "";
                     seatx.add(
                        "Position",
                        this.relativizeSeatPosition(
                           pos, seatTransform, turretPos, barrelPos, pwsChain != null ? pwsChain[0] : null, pwsChain != null ? pwsChain[1] : null
                        )
                     );
                     if (seatsOrientations.containsKey(1)) {
                        seatx.addProperty("Orientation", this.round(seatsOrientations.get(1), 1));
                     }

                     if (seatsCameraPositions.containsKey(1)) {
                        this.applyCameraPos(
                           seatx,
                           1,
                           seatsPositions,
                           seatsCameraPositions,
                           turretPos,
                           barrelPos,
                           pwsChain != null ? pwsChain[0] : null,
                           pwsChain != null ? pwsChain[1] : null,
                           isAircraft
                        );
                     }
                  }
               }

               if (!terrainCompatPositions.isEmpty()) {
                  JsonArray terrainCompatArray = new JsonArray();

                  for (JsonArray posx : terrainCompatPositions) {
                     terrainCompatArray.add(posx);
                  }

                  vehicleJson.add("TerrainCompat", terrainCompatArray);
               }

               if (pwsChain != null) {
                  vehicleJson.add("PassengerWeaponStationPos", pwsChain[0]);
                  vehicleJson.add("PassengerWeaponStationBarrelPos", pwsChain[1]);
               }

               if (turretCustomPitch != 0.0) {
                  vehicleJson.addProperty("TurretCustomPitch", this.round(turretCustomPitch, 3));
               }

               applyModelPaths(vehicleJson, baseName);
               Files.createDirectories(vehicleFile.getParent());
               Files.writeString(vehicleFile, compactJson(GSON.toJson(vehicleJson)));
            }

            this.generateSuperbwarfareVehicleConfig(superbwarfareOutputPath, baseName);
            this.generateSuperbwarfareVehicleConfig(dragonriseAssetOutputPath, baseName);
         }
      } catch (Exception var40) {
         throw new RuntimeException("Failed to process: " + geoFile.getFileName(), var40);
      }
   }

   private static boolean hasBuildUnderObb(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         Map<String, JsonObject> boneMap = new HashMap<>();

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  boneMap.put(bone.get("name").getAsString(), bone);
               }
            }
         }

         for (JsonObject bone : boneMap.values()) {
            if (bone.get("name").getAsString().equals("Build")) {
               String parent = bone.has("parent") ? bone.get("parent").getAsString() : null;
               Set<String> visited = new HashSet<>();

               while (parent != null && visited.add(parent)) {
                  if (parent.toLowerCase().contains("obb")) {
                     return true;
                  }

                  JsonObject parentBone = boneMap.get(parent);
                  if (parentBone == null) {
                     break;
                  }

                  parent = parentBone.has("parent") ? parentBone.get("parent").getAsString() : null;
               }
            }
         }

         return false;
      }
   }

   private static boolean hasBuildBone(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  if (bone.get("name").getAsString().equals("Build")) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   private static boolean isAircraft(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         Map<String, JsonObject> boneMap = new HashMap<>();
         boolean hasPlane = false;
         boolean hasObb = false;

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String name = bone.get("name").getAsString();
                  boneMap.put(name, bone);
                  if (name.equalsIgnoreCase("Plane")) {
                     hasPlane = true;
                  }

                  if (name.toLowerCase().contains("obb")) {
                     hasObb = true;
                  }
               }
            }
         }

         if (hasPlane && hasObb) {
            for (JsonObject bonex : boneMap.values()) {
               if (bonex.get("name").getAsString().equalsIgnoreCase("Plane")) {
                  String parent = bonex.has("parent") ? bonex.get("parent").getAsString() : null;
                  Set<String> visited = new HashSet<>();

                  while (parent != null && visited.add(parent)) {
                     if (parent.toLowerCase().contains("obb")) {
                        return true;
                     }

                     JsonObject parentBone = boneMap.get(parent);
                     if (parentBone == null) {
                        break;
                     }

                     parent = parentBone.has("parent") ? parentBone.get("parent").getAsString() : null;
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private static boolean hasObbBone(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  if (bone.get("name").getAsString().toLowerCase().contains("obb")) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   private void generateSuperbwarfareVehicleConfig(Path outputPath, String baseName) throws Exception {
      Path vehicleFile = outputPath.resolve(baseName + ".json");
      JsonObject vehicleJson;
      if (Files.exists(vehicleFile)) {
         String vehicleContent = Files.readString(vehicleFile);
         vehicleJson = JsonParser.parseString(vehicleContent).getAsJsonObject();
      } else {
         vehicleJson = new JsonObject();
         vehicleJson.addProperty("ID", "dragonrise_reforge:" + baseName);
      }

      applyModelPaths(vehicleJson, baseName);
      Files.createDirectories(vehicleFile.getParent());
      Files.writeString(vehicleFile, compactJson(GSON.toJson(vehicleJson)));
   }

   private static void applyModelPaths(JsonObject vehicleJson, String baseName) {
      String modelPath = "dragonrise_reforge:models/bedrock/vehicle/" + baseName + ".geo.json";
      String texturePath = "dragonrise_reforge:textures/entity/" + baseName + ".png";
      if (!vehicleJson.has("Model")) {
         JsonObject model = new JsonObject();
         model.addProperty("Model", modelPath);
         model.addProperty("Texture", texturePath);
         vehicleJson.add("Model", model);
      } else {
         JsonObject model = vehicleJson.getAsJsonObject("Model");
         if (!model.has("Model")) {
            model.addProperty("Model", modelPath);
         }

         if (!model.has("Texture")) {
            model.addProperty("Texture", texturePath);
         }
      }

      if (!vehicleJson.has("Models")) {
         JsonArray models = new JsonArray();
         JsonObject entry = new JsonObject();
         entry.addProperty("Model", modelPath);
         entry.addProperty("Texture", texturePath);
         models.add(entry);
         vehicleJson.add("Models", models);
      } else {
         boolean pointsToSelf = false;

         for (JsonElement e : vehicleJson.getAsJsonArray("Models")) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("Model") && o.get("Model").getAsString().endsWith(baseName + ".geo.json")) {
               pointsToSelf = true;
               break;
            }
         }

         if (!pointsToSelf) {
            JsonArray correct = new JsonArray();
            JsonObject entry = new JsonObject();
            entry.addProperty("Model", modelPath);
            entry.addProperty("Texture", texturePath);
            correct.add(entry);
            vehicleJson.add("Models", correct);
         }
      }
   }

   private static String compactJson(String json) {
      Pattern pattern = Pattern.compile("\\[\\s*\\n((?:\\s*[-\\d.]+,\\s*\\n)*\\s*[-\\d.]+\\s*)\\]");
      Matcher matcher = pattern.matcher(json);
      StringBuffer sb = new StringBuffer();

      while (matcher.find()) {
         String inner = matcher.group(1).replaceAll("\\s+", "");
         matcher.appendReplacement(sb, "[" + inner + "]");
      }

      matcher.appendTail(sb);
      return sb.toString();
   }

   private JsonArray extractOBBList(JsonObject geoJson, JsonArray turretPos, double theta) {
      JsonArray obbList = new JsonArray();
      double turretPivotX = turretPos != null ? turretPos.get(0).getAsDouble() * 16.0 : 0.0;
      double turretPivotY = turretPos != null ? turretPos.get(1).getAsDouble() * 16.0 : 0.0;
      double turretPivotZ = turretPos != null ? -turretPos.get(2).getAsDouble() * 16.0 : 0.0;
      if (!geoJson.has("minecraft:geometry")) {
         return obbList;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.toLowerCase().contains("obb") && !boneName.equals("Obb")) {
                     JsonObject obbEntry = new JsonObject();
                     obbEntry.add("Size", this.extractSize(bone));
                     obbEntry.add("Position", this.extractOBBPosition(bone, turretPivotX, turretPivotY, turretPivotZ, boneName, theta));
                     if (bone.has("rotation")) {
                        JsonArray rotation = bone.getAsJsonArray("rotation");
                        if (rotation.size() >= 3) {
                           double rx = rotation.get(0).getAsDouble();
                           double ry = -rotation.get(1).getAsDouble();
                           double rz = -rotation.get(2).getAsDouble();
                           if (rx != 0.0 || ry != 0.0 || rz != 0.0) {
                              JsonArray customRotate = new JsonArray();
                              customRotate.add(this.round(rx, 3));
                              customRotate.add(this.round(ry, 3));
                              customRotate.add(this.round(rz, 3));
                              obbEntry.add("CustomRotate", customRotate);
                           }
                        }
                     }

                     if (boneName.startsWith("MainEngineObb")) {
                        obbEntry.addProperty("Part", "MainEngine");
                     } else if (boneName.startsWith("SubEngineObb")) {
                        obbEntry.addProperty("Part", "SubEngine");
                     } else if (boneName.startsWith("WheelRightObb")) {
                        obbEntry.addProperty("Part", "WheelRight");
                     } else if (boneName.startsWith("WheelLeftObb")) {
                        obbEntry.addProperty("Part", "WheelLeft");
                     } else if (boneName.startsWith("TurretObb")) {
                        obbEntry.addProperty("Part", "Turret");
                        if (!boneName.equals("TurretObb")) {
                           obbEntry.addProperty("Transform", "Turret");
                           obbEntry.addProperty("Rotation", "Turret");
                        }
                     } else if (boneName.contains("CollisionObb")) {
                        obbEntry.addProperty("Part", "Collision");
                     }

                     obbList.add(obbEntry);
                  }
               }
            }
         }

         return obbList;
      }
   }

   private JsonArray extractOBBPosition(JsonObject bone, double turretPivotX, double turretPivotY, double turretPivotZ, String boneName, double theta) {
      JsonArray position = new JsonArray();
      if (bone.has("pivot")) {
         JsonArray pivot = bone.getAsJsonArray("pivot");
         double xValue = pivot.get(0).getAsDouble();
         double yValue = pivot.get(1).getAsDouble();
         double zValue = pivot.get(2).getAsDouble();
         if (boneName.startsWith("TurretObb") && !boneName.equals("TurretObb")) {
            xValue -= turretPivotX;
            yValue -= turretPivotY;
            zValue -= turretPivotZ;
            if (theta != 0.0) {
               double rad = Math.toRadians(theta);
               double c = Math.cos(rad);
               double s = Math.sin(rad);
               double ny = yValue * c + zValue * s;
               double nz = -yValue * s + zValue * c;
               yValue = ny;
               zValue = nz;
            }
         }

         position.add(this.round(xValue / 16.0, 3));
         position.add(this.round(yValue / 16.0, 3));
         position.add(this.round(-zValue / 16.0, 3));
      }

      return position;
   }

   private double extractTurretCustomPitch(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return 0.0;
      } else {
         Map<String, JsonObject> boneMap = new HashMap<>();

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  boneMap.put(bone.get("name").getAsString(), bone);
               }
            }
         }

         JsonObject turret = boneMap.get("turret");
         if (turret == null) {
            return 0.0;
         } else {
            JsonArray rotation = null;
            if (turret.has("parent")) {
               JsonObject tiltBone = boneMap.get(turret.get("parent").getAsString());
               if (tiltBone != null && tiltBone.has("rotation")) {
                  rotation = tiltBone.getAsJsonArray("rotation");
               }
            }

            if (rotation == null && turret.has("rotation")) {
               rotation = turret.getAsJsonArray("rotation");
            }

            return rotation != null && rotation.size() >= 1 ? rotation.get(0).getAsDouble() : 0.0;
         }
      }
   }

   private void untiltAroundTurret(JsonArray pos, JsonArray turretPos, double theta) {
      if (theta != 0.0 && turretPos != null) {
         double turretX = turretPos.get(0).getAsDouble() * 16.0;
         double turretY = turretPos.get(1).getAsDouble() * 16.0;
         double turretZ = -turretPos.get(2).getAsDouble() * 16.0;
         double mx = pos.get(0).getAsDouble() * 16.0;
         double my = pos.get(1).getAsDouble() * 16.0;
         double mz = -pos.get(2).getAsDouble() * 16.0;
         double ox = mx - turretX;
         double oy = my - turretY;
         double oz = mz - turretZ;
         double rad = Math.toRadians(theta);
         double c = Math.cos(rad);
         double s = Math.sin(rad);
         double ny = oy * c + oz * s;
         double nz = -oy * s + oz * c;
         pos.set(0, new JsonPrimitive(this.round((ox + turretX) / 16.0, 3)));
         pos.set(1, new JsonPrimitive(this.round((ny + turretY) / 16.0, 3)));
         pos.set(2, new JsonPrimitive(this.round(-(nz + turretZ) / 16.0, 3)));
      }
   }

   private void relativizeToPivots(JsonArray pos, JsonArray... pivots) {
      for (int axis = 0; axis < 3; axis++) {
         double value = pos.get(axis).getAsDouble();

         for (JsonArray pivot : pivots) {
            value -= pivot.get(axis).getAsDouble();
         }

         pos.set(axis, new JsonPrimitive(this.round(value, 3)));
      }
   }

   private JsonArray relativizeSeatPosition(
      JsonArray pos, String seatTransform, JsonArray turretPos, JsonArray barrelPos, JsonArray pwsPos, JsonArray pwsBarrelPos
   ) {
      JsonArray adjusted = new JsonArray();
      adjusted.add(pos.get(0).getAsDouble());
      adjusted.add(pos.get(1).getAsDouble());
      adjusted.add(pos.get(2).getAsDouble());
      if (turretPos != null && seatTransform != null) {
         if ("Turret".equals(seatTransform)) {
            this.relativizeToPivots(adjusted, turretPos);
         } else if ("Barrel".equals(seatTransform)) {
            if (barrelPos != null) {
               this.relativizeToPivots(adjusted, turretPos, barrelPos);
            }
         } else if ("WeaponStation".equals(seatTransform)) {
            if (pwsPos != null) {
               this.relativizeToPivots(adjusted, turretPos, pwsPos);
            }
         } else if ("WeaponStationBarrel".equals(seatTransform) && pwsPos != null && pwsBarrelPos != null) {
            this.relativizeToPivots(adjusted, turretPos, pwsPos, pwsBarrelPos);
         }

         return adjusted;
      } else {
         return adjusted;
      }
   }

   private JsonArray extractTurretPos(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return null;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.equalsIgnoreCase("turret") && bone.has("pivot")) {
                     JsonArray pivot = bone.getAsJsonArray("pivot");
                     JsonArray position = new JsonArray();
                     position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                     position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                     position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                     return position;
                  }
               }
            }
         }

         return null;
      }
   }

   private JsonArray extractBarrelPos(JsonObject geoJson, JsonArray turretPos, double theta) {
      if (!geoJson.has("minecraft:geometry")) {
         return null;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.equalsIgnoreCase("barrel") && bone.has("pivot")) {
                     JsonArray pivot = bone.getAsJsonArray("pivot");
                     JsonArray position = new JsonArray();
                     double turretX = turretPos != null ? turretPos.get(0).getAsDouble() * 16.0 : 0.0;
                     double turretY = turretPos != null ? turretPos.get(1).getAsDouble() * 16.0 : 0.0;
                     double turretZ = turretPos != null ? -turretPos.get(2).getAsDouble() * 16.0 : 0.0;
                     double ox = pivot.get(0).getAsDouble() - turretX;
                     double oy = pivot.get(1).getAsDouble() - turretY;
                     double oz = pivot.get(2).getAsDouble() - turretZ;
                     if (theta != 0.0) {
                        double rad = Math.toRadians(theta);
                        double c = Math.cos(rad);
                        double s = Math.sin(rad);
                        double ny = oy * c + oz * s;
                        double nz = -oy * s + oz * c;
                        oy = ny;
                        oz = nz;
                     }

                     position.add(this.round(ox / 16.0, 3));
                     position.add(this.round(oy / 16.0, 3));
                     position.add(this.round(-oz / 16.0, 3));
                     return position;
                  }
               }
            }
         }

         return null;
      }
   }

   private Map<String, JsonArray> extractWeaponPositions(JsonObject geoJson, double theta) {
      Map<String, JsonArray> weaponPositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return weaponPositions;
      } else {
         JsonArray geometries = geoJson.getAsJsonArray("minecraft:geometry");
         double[] pitchPivot = null;

         label101:
         for (JsonElement geomElement : geometries) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               Iterator bones = geometry.getAsJsonArray("bones").iterator();

               while (true) {
                  if (bones.hasNext()) {
                     JsonElement boneElement = (JsonElement)bones.next();
                     JsonObject bone = boneElement.getAsJsonObject();
                     if (!bone.get("name").getAsString().equals("passengerWeaponStationPitch") || !bone.has("pivot")) {
                        continue;
                     }

                     JsonArray pv = bone.getAsJsonArray("pivot");
                     pitchPivot = new double[]{pv.get(0).getAsDouble(), pv.get(1).getAsDouble(), pv.get(2).getAsDouble()};
                  }

                  if (pitchPivot != null) {
                     break label101;
                  }
                  break;
               }
            }
         }

         for (JsonElement geomElementx : geometries) {
            JsonObject geometry = geomElementx.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.startsWith("CannonPos") && bone.has("pivot")) {
                     this.addWeaponPosition(weaponPositions, "Cannon", boneName, "CannonPos", bone);
                  } else if (boneName.startsWith("MachineGunPos") && bone.has("pivot")) {
                     this.addWeaponPosition(weaponPositions, "MachineGun", boneName, "MachineGunPos", bone);
                  } else if (boneName.startsWith("MissilePos") && bone.has("pivot")) {
                     this.addWeaponPosition(weaponPositions, "Missile", boneName, "MissilePos", bone);
                  } else if (boneName.startsWith("BombPos") && bone.has("pivot")) {
                     this.addWeaponPosition(weaponPositions, "Bomb", boneName, "BombPos", bone);
                  } else if (boneName.startsWith("RocketPos") && bone.has("pivot")) {
                     this.addWeaponPosition(weaponPositions, "Rocket", boneName, "RocketPos", bone);
                  } else if (boneName.startsWith("PassengerMachineGunPos") && bone.has("pivot")) {
                     if (pitchPivot != null) {
                        JsonArray pivot = bone.getAsJsonArray("pivot");
                        double ox = pivot.get(0).getAsDouble() - pitchPivot[0];
                        double oy = pivot.get(1).getAsDouble() - pitchPivot[1];
                        double oz = pivot.get(2).getAsDouble() - pitchPivot[2];
                        if (theta != 0.0) {
                           double rad = Math.toRadians(theta);
                           double c = Math.cos(rad);
                           double s = Math.sin(rad);
                           double ny = oy * c + oz * s;
                           double nz = -oy * s + oz * c;
                           oy = ny;
                           oz = nz;
                        }

                        JsonArray pos = new JsonArray();
                        pos.add(this.round(ox / 16.0, 3));
                        pos.add(this.round(oy / 16.0, 3));
                        pos.add(this.round(-oz / 16.0, 3));
                        weaponPositions.computeIfAbsent("PassengerMachineGun", k -> new JsonArray()).add(pos);
                     } else {
                        this.addWeaponPosition(weaponPositions, "PassengerMachineGun", boneName, "PassengerMachineGunPos", bone);
                     }
                  }
               }
            }
         }

         return weaponPositions;
      }
   }

   private Map<String, JsonArray> extractDummyWeaponPositions(JsonObject geoJson, JsonObject vehicleJson) {
      Map<String, JsonArray> weaponPositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return weaponPositions;
      } else {
         Map<Integer, List<String>> seatWeapons = new HashMap<>();
         if (vehicleJson != null && vehicleJson.has("Seats")) {
            JsonElement seatsElement = vehicleJson.get("Seats");
            if (seatsElement.isJsonArray()) {
               JsonArray seats = seatsElement.getAsJsonArray();

               for (int i = 0; i < seats.size(); i++) {
                  JsonObject seat = seats.get(i).getAsJsonObject();
                  if (seat.has("Weapons") && seat.get("Weapons").isJsonArray()) {
                     List<String> names = new ArrayList<>();

                     for (JsonElement w : seat.getAsJsonArray("Weapons")) {
                        names.add(w.getAsString());
                     }

                     seatWeapons.put(i + 1, names);
                  }
               }
            } else if (seatsElement.isJsonObject()) {
               JsonObject seat = seatsElement.getAsJsonObject();
               if (seat.has("Weapons") && seat.get("Weapons").isJsonArray()) {
                  List<String> names = new ArrayList<>();

                  for (JsonElement w : seat.getAsJsonArray("Weapons")) {
                     names.add(w.getAsString());
                  }

                  seatWeapons.put(1, names);
               }
            }
         }

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.startsWith("dummy_") && bone.has("pivot")) {
                     String[] parts = boneName.split("_");
                     if (parts.length >= 4) {
                        int seatIndex;
                        int weaponIndex;
                        try {
                           seatIndex = Integer.parseInt(parts[1]);
                           weaponIndex = Integer.parseInt(parts[2]);
                        } catch (NumberFormatException var19) {
                           continue;
                        }

                        if (seatIndex >= 0 && weaponIndex >= 0) {
                           List<String> weapons = seatWeapons.get(seatIndex + 1);
                           if (weapons != null && weaponIndex < weapons.size()) {
                              String weaponName = weapons.get(weaponIndex);
                              JsonArray pivot = bone.getAsJsonArray("pivot");
                              JsonArray pos = new JsonArray();
                              pos.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                              pos.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                              pos.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                              weaponPositions.computeIfAbsent(weaponName, k -> new JsonArray()).add(pos);
                           }
                        }
                     }
                  }
               }
            }
         }

         return weaponPositions;
      }
   }

   private Map<String, JsonArray> extractNacellePositions(JsonObject geoJson) {
      Map<String, JsonArray> nacellePositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return nacellePositions;
      } else {
         JsonArray defaultPositions = new JsonArray();

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.startsWith("NacellePos") && bone.has("pivot")) {
                     JsonArray pivot = bone.getAsJsonArray("pivot");
                     JsonArray pos = new JsonArray();
                     pos.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                     pos.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                     pos.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                     String weaponName = boneName.substring("NacellePos".length());
                     if (weaponName.isEmpty()) {
                        defaultPositions.add(pos);
                     } else {
                        nacellePositions.computeIfAbsent(weaponName, k -> new JsonArray()).add(pos);
                     }
                  }
               }
            }
         }

         if (!defaultPositions.isEmpty()) {
            nacellePositions.put("__ALL__", defaultPositions);
         }

         return nacellePositions;
      }
   }

   private boolean checkSeatsPos1(JsonObject geoJson) {
      if (!geoJson.has("minecraft:geometry")) {
         return false;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.equals("SeatsPos1")) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   private Map<Integer, Double> extractSeatsOrientations(JsonObject geoJson) {
      Map<Integer, Double> seatsOrientations = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return seatsOrientations;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.startsWith("SeatsPos") && bone.has("rotation")) {
                     int index = this.extractIndex(boneName, "SeatsPos");
                     if (index > 0) {
                        JsonArray rotation = bone.getAsJsonArray("rotation");
                        if (rotation.size() >= 2) {
                           seatsOrientations.put(index, -rotation.get(1).getAsDouble());
                        }
                     }
                  }
               }
            }
         }

         return seatsOrientations;
      }
   }

   private Map<Integer, JsonArray> extractSeatsPositions(JsonObject geoJson) {
      Map<Integer, JsonArray> seatsPositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return seatsPositions;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.startsWith("SeatsPos") && bone.has("pivot")) {
                     int index = this.extractIndex(boneName, "SeatsPos");
                     if (index > 0) {
                        JsonArray pivot = bone.getAsJsonArray("pivot");
                        JsonArray position = new JsonArray();
                        position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                        position.add(this.round(pivot.get(1).getAsDouble() / 16.0 - 1.61, 3));
                        position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                        seatsPositions.put(index, position);
                     }
                  }
               }
            }
         }

         return seatsPositions;
      }
   }

   private Map<Integer, JsonArray> extractSeatsCameraPositions(JsonObject geoJson) {
      Map<Integer, JsonArray> seatsCameraPositions = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return seatsCameraPositions;
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.startsWith("SeatsCameraPos") && bone.has("pivot")) {
                     int index = this.extractIndex(boneName, "SeatsCameraPos");
                     if (index > 0) {
                        JsonArray pivot = bone.getAsJsonArray("pivot");
                        JsonArray position = new JsonArray();
                        position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                        position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                        position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                        seatsCameraPositions.put(index, position);
                     }
                  }
               }
            }
         }

         return seatsCameraPositions;
      }
   }

   private void applyCameraPos(
      JsonObject seat,
      int seatIndex,
      Map<Integer, JsonArray> seatsPositions,
      Map<Integer, JsonArray> seatsCameraPositions,
      JsonArray turretPos,
      JsonArray barrelPos,
      JsonArray pwsPos,
      JsonArray pwsBarrelPos,
      boolean isAircraft
   ) {
      JsonObject cameraPos;
      if (seat.has("CameraPos")) {
         cameraPos = seat.getAsJsonObject("CameraPos");
      } else {
         cameraPos = new JsonObject();
         seat.add("CameraPos", cameraPos);
      }

      String seatTransform = seat.has("Transform") ? seat.get("Transform").getAsString() : "";
      String cameraTransform = cameraPos.has("Transform") ? cameraPos.get("Transform").getAsString() : seatTransform;
      if (seatsCameraPositions.containsKey(seatIndex)) {
         JsonArray camPos = seatsCameraPositions.get(seatIndex);
         JsonArray adjusted = this.relativizeSeatPosition(camPos, cameraTransform, turretPos, barrelPos, pwsPos, pwsBarrelPos);
         cameraPos.addProperty("UseFixedCameraPos", true);
         cameraPos.add("Position", adjusted);
         cameraPos.add("ZoomPosition", adjusted);
      } else {
         cameraPos.addProperty("UseFixedCameraPos", false);
         if (isAircraft) {
            cameraPos.addProperty("Transform", "Vehicle");
            if (cameraPos.has("Direction")) {
               cameraPos.remove("Direction");
            }
         } else if ("WeaponStation".equals(seatTransform)) {
            cameraPos.addProperty("Transform", "WeaponStation");
            cameraPos.addProperty("Direction", "WeaponStationBarrel");
         } else {
            cameraPos.addProperty("Transform", "Turret");
            cameraPos.addProperty("Direction", "Barrel");
         }

         if (seatsPositions.containsKey(seatIndex)) {
            JsonArray rawPos = seatsPositions.get(seatIndex);
            JsonArray zoomRaw = new JsonArray();
            zoomRaw.add(rawPos.get(0));
            zoomRaw.add(this.round(rawPos.get(1).getAsDouble() + 1.61, 3));
            zoomRaw.add(rawPos.get(2));
            cameraPos.add("ZoomPosition", this.relativizeSeatPosition(zoomRaw, cameraTransform, turretPos, barrelPos, pwsPos, pwsBarrelPos));
         }
      }
   }

   private List<JsonArray> extractTerrainCompatPositions(JsonObject geoJson) {
      Map<Integer, JsonArray> tempMap = new HashMap<>();
      if (!geoJson.has("minecraft:geometry")) {
         return new ArrayList<>();
      } else {
         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  String boneName = bone.get("name").getAsString();
                  if (boneName.startsWith("TerrainCompatPos") && bone.has("pivot")) {
                     int index = this.extractIndex(boneName, "TerrainCompatPos");
                     if (index > 0) {
                        JsonArray pivot = bone.getAsJsonArray("pivot");
                        JsonArray position = new JsonArray();
                        position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
                        position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
                        position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
                        tempMap.put(index, position);
                     }
                  }
               }
            }
         }

         List<JsonArray> terrainCompatPositions = new ArrayList<>();
         int maxIndex = tempMap.keySet().stream().max(Integer::compareTo).orElse(0);

         for (int i = 1; i <= maxIndex; i++) {
            if (tempMap.containsKey(i)) {
               terrainCompatPositions.add(tempMap.get(i));
            }
         }

         return terrainCompatPositions;
      }
   }

   private int extractIndex(String boneName, String prefix) {
      try {
         String numberPart = boneName.substring(prefix.length());
         return Integer.parseInt(numberPart);
      } catch (NumberFormatException var4) {
         return -1;
      }
   }

   private JsonArray[] extractPassengerWeaponStationChain(JsonObject geoJson, double theta) {
      if (!geoJson.has("minecraft:geometry")) {
         return null;
      } else {
         Map<String, JsonObject> boneMap = new HashMap<>();

         for (JsonElement geomElement : geoJson.getAsJsonArray("minecraft:geometry")) {
            JsonObject geometry = geomElement.getAsJsonObject();
            if (geometry.has("bones")) {
               for (JsonElement boneElement : geometry.getAsJsonArray("bones")) {
                  JsonObject bone = boneElement.getAsJsonObject();
                  boneMap.put(bone.get("name").getAsString(), bone);
               }
            }
         }

         JsonObject turret = boneMap.get("turret");
         JsonObject pwsYaw = boneMap.get("passengerWeaponStationYaw");
         JsonObject pitch = boneMap.get("passengerWeaponStationPitch");
         if (turret != null && pwsYaw != null && pitch != null && turret.has("pivot") && pwsYaw.has("pivot") && pitch.has("pivot")) {
            JsonArray turretPivot = turret.getAsJsonArray("pivot");
            JsonArray yawPivot = pwsYaw.getAsJsonArray("pivot");
            JsonArray pitchPivot = pitch.getAsJsonArray("pivot");
            double ox = yawPivot.get(0).getAsDouble() - turretPivot.get(0).getAsDouble();
            double oy = yawPivot.get(1).getAsDouble() - turretPivot.get(1).getAsDouble();
            double oz = yawPivot.get(2).getAsDouble() - turretPivot.get(2).getAsDouble();
            double bx = pitchPivot.get(0).getAsDouble() - yawPivot.get(0).getAsDouble();
            double by = pitchPivot.get(1).getAsDouble() - yawPivot.get(1).getAsDouble();
            double bz = pitchPivot.get(2).getAsDouble() - yawPivot.get(2).getAsDouble();
            if (theta != 0.0) {
               double rad = Math.toRadians(theta);
               double c = Math.cos(rad);
               double s = Math.sin(rad);
               double ny = oy * c + oz * s;
               double nz = -oy * s + oz * c;
               oy = ny;
               oz = nz;
               ny = by * c + bz * s;
               nz = -by * s + bz * c;
               by = ny;
               bz = nz;
            }

            JsonArray pos = new JsonArray();
            pos.add(this.round(ox / 16.0, 3));
            pos.add(this.round(oy / 16.0, 3));
            pos.add(this.round(-oz / 16.0, 3));
            JsonArray barrelPos = new JsonArray();
            barrelPos.add(this.round(bx / 16.0, 3));
            barrelPos.add(this.round(by / 16.0, 3));
            barrelPos.add(this.round(-bz / 16.0, 3));
            return new JsonArray[]{pos, barrelPos};
         } else {
            return null;
         }
      }
   }

   private void addWeaponPosition(Map<String, JsonArray> weaponPositions, String weaponName, String boneName, String prefix, JsonObject bone) {
      JsonArray positions;
      if (weaponPositions.containsKey(weaponName)) {
         positions = weaponPositions.get(weaponName);
      } else {
         positions = new JsonArray();
         weaponPositions.put(weaponName, positions);
      }

      JsonArray pivot = bone.getAsJsonArray("pivot");
      JsonArray pos = new JsonArray();
      pos.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
      pos.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
      pos.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
      positions.add(pos);
   }

   private JsonArray extractSize(JsonObject bone) {
      JsonArray size = new JsonArray();
      if (bone.has("cubes") && bone.getAsJsonArray("cubes").size() > 0) {
         JsonObject cube = bone.getAsJsonArray("cubes").get(0).getAsJsonObject();
         if (cube.has("size")) {
            for (JsonElement element : cube.getAsJsonArray("size")) {
               size.add(this.round(element.getAsDouble() / 32.0, 3));
            }
         }
      }

      return size;
   }

   private JsonArray extractPosition(JsonObject bone) {
      JsonArray position = new JsonArray();
      if (bone.has("pivot")) {
         JsonArray pivot = bone.getAsJsonArray("pivot");
         position.add(this.round(pivot.get(0).getAsDouble() / 16.0, 3));
         position.add(this.round(pivot.get(1).getAsDouble() / 16.0, 3));
         position.add(this.round(-pivot.get(2).getAsDouble() / 16.0, 3));
      }

      return position;
   }

   private double round(double value, int places) {
      double scale = Math.pow(10.0, places);
      return Math.round(value * scale) / scale;
   }

   public String getName() {
      return "Geo OBB Data Provider";
   }
}
