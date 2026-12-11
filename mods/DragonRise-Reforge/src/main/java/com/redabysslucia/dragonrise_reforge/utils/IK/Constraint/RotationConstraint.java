package com.redabysslucia.dragonrise_reforge.utils.IK.Constraint;

import org.joml.Vector3f;
import org.joml.Vector3fc;

public abstract class RotationConstraint implements IConstraint {
   public abstract Vector3f apply(Vector3f var1, Vector3fc var2, Vector3fc var3);

   public Vector3f findPerpendicular(Vector3f axis) {
      Vector3f temp = new Vector3f(axis);
      Vector3f perpendicular = new Vector3f(1.0F, 0.0F, 0.0F).cross(temp);
      if (perpendicular.lengthSquared() < 1.0E-10) {
         perpendicular = new Vector3f(0.0F, 0.0F, 1.0F).cross(temp);
      }

      return perpendicular.normalize();
   }
}
