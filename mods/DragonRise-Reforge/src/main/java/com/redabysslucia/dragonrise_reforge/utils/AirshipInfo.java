package com.redabysslucia.dragonrise_reforge.utils;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.annotations.SerializedName;

public class AirshipInfo extends EngineInfo {
   @SerializedName("SteeringSpeed")
   public float steeringSpeed = 0.1F;
   @SerializedName("MaxForwardSpeedRate")
   public float maxForwardSpeedRate = 0.2F;
   @SerializedName("MaxBackwardSpeedRate")
   public float maxBackwardSpeedRate = -0.1F;
   @SerializedName("LiftSpeedRate")
   public float liftSpeedRate = 0.2F;
   @SerializedName("SinkSpeedRate")
   public float sinkSpeedRate = -0.1F;
   @SerializedName("DragHorizontal")
   public float dragHorizontal = 0.02F;
   @SerializedName("DragVertical")
   public float dragVertical = 0.01F;

   public void work(VehicleEntity vehicle) {
      AirshipEngineUtils.airshipEngine(vehicle, this);
   }
}
