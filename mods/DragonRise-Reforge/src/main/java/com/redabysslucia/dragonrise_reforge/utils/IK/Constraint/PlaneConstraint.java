package com.redabysslucia.dragonrise_reforge.utils.IK.Constraint;

import org.joml.Vector3f;
import org.joml.Vector3fc;

public class PlaneConstraint extends RotationConstraint {
   private final Vector3f planeNormal;

   public PlaneConstraint(Vector3fc planeNormal) {
      this.planeNormal = new Vector3f(planeNormal).normalize();
   }

   @Override
   public Vector3f apply(Vector3f desiredDirection, Vector3fc parentPos, Vector3fc currentPos) {
      Vector3f projected = new Vector3f(desiredDirection);
      double dot = projected.dot(this.planeNormal);
      projected.sub(this.planeNormal.mul((float)dot, new Vector3f()));
      return projected.normalize();
   }
}
