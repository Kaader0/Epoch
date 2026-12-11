package com.redabysslucia.dragonrise_reforge.utils.IK;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class FABRIK {
   private final FABRIK.Config config;
   private final List<Joint> joints;
   private final Vector3f[] positions;
   private final double[] lengths;

   public FABRIK(List<Joint> joints, FABRIK.Config config) {
      this.joints = new ArrayList<>(joints);
      this.config = config;
      this.positions = new Vector3f[joints.size()];
      this.lengths = new double[joints.size() - 1];
      this.initialize();
   }

   private void initialize() {
      for (int i = 0; i < this.joints.size(); i++) {
         this.positions[i] = new Vector3f(this.joints.get(i).getPosition());
      }

      for (int i = 0; i < this.joints.size() - 1; i++) {
         this.lengths[i] = this.positions[i].distance(this.positions[i + 1]);
      }
   }

   public boolean solve(Vector3fc target) {
      return this.solve(target, null);
   }

   public boolean solve(Vector3fc target, Quaternionfc targetOrientation) {
      Vector3f basePosition = new Vector3f(this.positions[0]);
      double totalLength = Arrays.stream(this.lengths).sum();
      if (!this.config.allowStretching) {
         double distanceToTarget = basePosition.distance(target);
         if (distanceToTarget > totalLength * this.config.stretchingLimit) {
            this.stretchToTarget(target);
            return false;
         }
      }

      for (int iteration = 0; iteration < this.config.maxIterations; iteration++) {
         this.forwardPass(target, targetOrientation);
         this.backwardPass(basePosition);
         if (this.checkConvergence(target)) {
            return true;
         }
      }

      return false;
   }

   private void forwardPass(Vector3fc target, Quaternionfc targetOrientation) {
      this.positions[this.positions.length - 1].set(target);

      for (int i = this.positions.length - 2; i >= 0; i--) {
         Vector3f direction = new Vector3f();
         this.positions[i + 1].sub(this.positions[i], direction);
         if (this.config.useConstraints && i < this.joints.size() - 1) {
            Joint joint = this.joints.get(i + 1);
            direction = this.applyConstraints(direction, joint, i, false);
         }

         direction.normalize();
         direction.mul((float)this.lengths[i]);
         this.positions[i].set(this.positions[i + 1]).sub(direction);
      }

      if (this.config.useConstraints && targetOrientation != null) {
         this.applyEndEffectorConstraint(targetOrientation);
      }
   }

   private void backwardPass(Vector3fc basePosition) {
      this.positions[0].set(basePosition);

      for (int i = 0; i < this.positions.length - 1; i++) {
         Vector3f direction = new Vector3f();
         this.positions[i + 1].sub(this.positions[i], direction);
         if (this.config.useConstraints) {
            Joint joint = this.joints.get(i + 1);
            direction = this.applyConstraints(direction, joint, i, true);
         }

         direction.normalize();
         direction.mul((float)this.lengths[i]);
         this.positions[i + 1].set(this.positions[i]).add(direction);
      }
   }

   private Vector3f applyConstraints(Vector3f direction, Joint joint, int segmentIndex, boolean isBackward) {
      if (!joint.hasConstraints()) {
         return direction;
      } else {
         Vector3f parentPos = isBackward ? this.positions[segmentIndex] : this.positions[segmentIndex + 1];
         Vector3f currentPos = isBackward ? this.positions[segmentIndex + 1] : this.positions[segmentIndex];
         return joint.applyConstraint(direction, parentPos, currentPos);
      }
   }

   private void applyEndEffectorConstraint(Quaternionfc targetOrientation) {
      int lastIndex = this.positions.length - 1;
      if (lastIndex > 0) {
         Joint endJoint = this.joints.get(lastIndex);
         if (endJoint.hasOrientationConstraint()) {
            endJoint.applyOrientationConstraint(targetOrientation, this.positions[lastIndex - 1], this.positions[lastIndex]);
         }
      }
   }

   private void stretchToTarget(Vector3fc target) {
      Vector3f direction = new Vector3f(target).sub(this.positions[0]);
      direction.normalize();

      for (int i = 1; i < this.positions.length; i++) {
         direction.mul((float)this.lengths[i - 1]);
         this.positions[i].set(this.positions[i - 1]).add(direction);
         direction.normalize();
      }
   }

   private boolean checkConvergence(Vector3fc target) {
      Vector3f endPos = this.positions[this.positions.length - 1];
      return endPos.distanceSquared(target) < this.config.tolerance * this.config.tolerance;
   }

   public List<Vector3f> getJointPositions() {
      List<Vector3f> result = new ArrayList<>();

      for (Vector3f pos : this.positions) {
         result.add(new Vector3f(pos));
      }

      return result;
   }

   public List<Quaternionf> getJointRotations() {
      List<Quaternionf> rotations = new ArrayList<>();

      for (int i = 0; i < this.joints.size(); i++) {
         if (i == 0) {
            rotations.add(new Quaternionf());
         } else {
            Vector3f parentPos = this.positions[i - 1];
            Vector3f currentPos = this.positions[i];
            Vector3f restDirection = this.joints.get(i).getRestDirection();
            Quaternionf rotation = this.calculateRotation(restDirection, parentPos, currentPos);
            rotations.add(rotation);
         }
      }

      return rotations;
   }

   private Quaternionf calculateRotation(Vector3fc restDirection, Vector3fc parentPos, Vector3fc currentPos) {
      Vector3f currentDirection = new Vector3f(currentPos).sub(parentPos).normalize();
      Vector3f axis = new Vector3f(restDirection).cross(currentDirection);
      if (axis.lengthSquared() < 1.0E-10) {
         return new Quaternionf();
      } else {
         axis.normalize();
         double angle = Math.acos(restDirection.dot(currentDirection));
         return new Quaternionf().fromAxisAngleRad(axis, (float)angle);
      }
   }

   public static class Config {
      private double tolerance = 1.0E-5;
      private int maxIterations = 100;
      private boolean useConstraints = true;
      private boolean allowStretching = false;
      private double stretchingLimit = 1.5;

      public FABRIK.Config tolerance(double tolerance) {
         this.tolerance = tolerance;
         return this;
      }

      public FABRIK.Config maxIterations(int maxIterations) {
         this.maxIterations = maxIterations;
         return this;
      }

      public FABRIK.Config useConstraints(boolean useConstraints) {
         this.useConstraints = useConstraints;
         return this;
      }

      public FABRIK.Config allowStretching(boolean allowStretching) {
         this.allowStretching = allowStretching;
         return this;
      }

      public FABRIK.Config stretchingLimit(double stretchingLimit) {
         this.stretchingLimit = stretchingLimit;
         return this;
      }
   }
}
