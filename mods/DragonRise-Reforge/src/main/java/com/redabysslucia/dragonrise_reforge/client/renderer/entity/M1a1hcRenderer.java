package com.redabysslucia.dragonrise_reforge.client.renderer.entity;

import com.atsuishio.superbwarfare.client.renderer.entity.GeoVehicleRenderer;
import com.redabysslucia.dragonrise_reforge.entities.M1a1hcEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.util.Mth;

public class M1a1hcRenderer extends GeoVehicleRenderer<M1a1hcEntity> {
   private static final float[] MOVE_Y = new float[]{
      0.0F,
      0.11F,
      0.29F,
      1.11F,
      3.01F,
      5.11F,
      7.11F,
      9.21F,
      10.36F,
      11.91F,
      13.58F,
      15.81F,
      18.08F,
      19.71F,
      21.12F,
      21.41F,
      21.41F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.31F,
      21.71F,
      21.86F,
      21.81F,
      21.46F,
      20.11F,
      18.61F,
      16.31F,
      14.01F,
      12.31F,
      9.41F,
      7.01F,
      4.51F,
      2.1135F,
      1.09F,
      0.4F,
      -0.1F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F,
      0.0F
   };
   private static final float[] MOVE_Z = new float[]{
      0.0F,
      -4.49F,
      -6.69F,
      -9.09F,
      -13.39F,
      -17.69F,
      -21.89F,
      -26.19F,
      -28.29F,
      -29.99F,
      -31.31F,
      -31.49F,
      -31.27F,
      -29.99F,
      -28.37F,
      -26.19F,
      -21.69F,
      -17.29F,
      -12.79F,
      -8.29F,
      -3.79F,
      0.71F,
      5.21F,
      9.71F,
      14.21F,
      18.71F,
      23.21F,
      27.71F,
      32.21F,
      36.71F,
      41.21F,
      45.71F,
      50.21F,
      54.71F,
      59.21F,
      63.71F,
      68.21F,
      72.71F,
      77.21F,
      81.71F,
      86.21F,
      90.61F,
      92.86F,
      95.11F,
      97.46F,
      99.21F,
      100.46F,
      100.91F,
      100.66F,
      99.81F,
      96.61F,
      92.81F,
      89.01F,
      85.2095F,
      83.29F,
      81.0F,
      78.75F,
      76.5F,
      72.0F,
      67.5F,
      63.0F,
      58.5F,
      54.0F,
      49.5F,
      45.0F,
      40.5F,
      36.0F,
      31.5F,
      27.0F,
      22.5F,
      18.0F,
      13.5F,
      9.0F,
      4.5F,
      0.0F
   };
   private static final float[] ROT_X = new float[]{
      360.0F,
      357.0F,
      339.0F,
      334.0F,
      334.0F,
      315.0F,
      270.0F,
      225.0F,
      181.0F,
      177.0F,
      180.0F,
      180.0F,
      182.5F,
      186.5F,
      176.5F,
      138.5F,
      92.5F,
      54.0F,
      33.0F,
      33.0F,
      13.0F,
      0.0F,
      0.0F
   };
   private static final float[] TIMES = new float[]{
      0.0F,
      1.5833F,
      2.3333F,
      3.1667F,
      4.75F,
      6.3333F,
      7.9167F,
      9.5417F,
      10.3333F,
      11.125F,
      11.875F,
      12.7083F,
      13.4583F,
      14.2917F,
      15.0417F,
      15.875F,
      17.4583F,
      19.0417F,
      20.625F,
      22.2083F,
      23.7917F,
      25.4167F,
      27.0F,
      28.5833F,
      30.1667F,
      31.75F,
      33.3333F,
      34.9167F,
      36.5F,
      38.0833F,
      39.6667F,
      41.25F,
      42.875F,
      44.4583F,
      46.0417F,
      47.625F,
      49.2083F,
      50.7917F,
      52.375F,
      53.9583F,
      55.5417F,
      57.125F,
      57.9167F,
      58.75F,
      59.5417F,
      60.3333F,
      61.125F,
      61.9167F,
      62.7083F,
      63.5F,
      65.0833F,
      66.6667F,
      68.25F,
      69.8333F,
      70.5833F,
      71.4167F,
      72.2083F,
      73.0F,
      74.5833F,
      76.2083F,
      77.7917F,
      79.375F,
      80.9583F,
      82.5417F,
      84.125F,
      85.7083F,
      87.2917F,
      88.875F,
      90.4583F,
      92.0833F,
      93.6667F,
      95.25F,
      96.8333F,
      98.4167F,
      100.0F
   };
   private static final float[] ROT_TIMES = new float[]{
      0.0F,
      1.5833F,
      3.1667F,
      4.75F,
      9.5417F,
      11.125F,
      12.7083F,
      14.2917F,
      15.875F,
      17.4583F,
      19.0417F,
      53.9583F,
      55.5417F,
      57.125F,
      58.75F,
      60.3333F,
      61.9167F,
      63.5F,
      65.0833F,
      69.8333F,
      71.4167F,
      73.0F,
      100.0F
   };

   public M1a1hcRenderer(Context renderManager) {
      super(renderManager);
   }

   private static float sample(float[] times, float[] keys, float t) {
      if (t <= times[0]) {
         return keys[0];
      } else {
         int n = times.length;
         if (t >= times[n - 1]) {
            return keys[n - 1];
         } else {
            int lo = 0;
            int hi = n - 1;

            while (hi - lo > 1) {
               int mid = lo + hi >> 1;
               if (times[mid] <= t) {
                  lo = mid;
               } else {
                  hi = mid;
               }
            }

            float f = (t - times[lo]) / (times[hi] - times[lo]);
            return Mth.lerp(f, keys[lo], keys[hi]);
         }
      }
   }

   public float getBoneMoveY(float t) {
      return sample(TIMES, MOVE_Y, t);
   }

   public float getBoneMoveZ(float t) {
      return sample(TIMES, MOVE_Z, t);
   }

   public float getBoneRotX(float t) {
      return sample(ROT_TIMES, ROT_X, t);
   }

   public float getTrackDistance() {
      return 1.7857143F;
   }
}
