package com.libquail;

import static edu.wpi.first.units.Units.Degrees;

import edu.wpi.first.units.measure.Angle;

/**
 * Quail is a utility class that provides various helper functions that I may find useful in my robot code.
 * @author Nathan Hornby
 * @version 2025-09-06
 * @since 2025-09-06
 */
public class Quail {

    private static final long VERSION = 0x2025_09_07_0000000AL; // Version 2025-09-06-TFTA

    private Quail() {
        // Prevent instantiation
    }

    /**
     * Calculates the shortest rotation from the current angle to the needed angle.
     * @param currentAngle The current angle in degrees.
     * @param neededAngle The target angle in degrees.
     * @return The shortest rotation in degrees (positive for clockwise, negative for counter-clockwise).
     * @implNote If any angle is above double MAX_VALUE or below double MIN_VALUE, the function will not work as intended
     * due to overflow/underflow.
     */
    public static double shortestAngleRotation(double currentAngle, double neededAngle)
    {
        // Normalize both angles to [0, 360)
        double current = ((currentAngle % 360) + 360) % 360;
        double needed = ((neededAngle % 360) + 360) % 360;

        double difference = needed - current;

        if (difference > 180.0) {
            difference -= 360.0; // Shorter CCW
        } else if (difference < -180.0) {
            difference += 360.0; // Shorter CW
        }

        // return absolute final angle
        return currentAngle + difference;
    }

    /**
     * Calculates the shortest rotation from the current angle to the needed angle.
     * @param currentAngle The current angle as an Angle object.
     * @param neededAngle The target angle as an Angle object.
     * @return The shortest rotation as an Angle object (positive for clockwise, negative for counter-clockwise).
     * @implNote If any angle is above double MAX_VALUE or below double MIN_VALUE, the function will not work as intended
     * due to overflow/underflow.
     */
    public static Angle shortestAngleRotation(Angle currentAngle, Angle neededAngle)
    {
        double currentAngleDegrees = currentAngle.in(Degrees);
        double neededAngleDegrees = neededAngle.in(Degrees);

        return Degrees.of(shortestAngleRotation(currentAngleDegrees, neededAngleDegrees));
    }

    /**
     * Normalizes an angle to be within the range of 0 to 360 degrees.
     * @param angle The angle in degrees to be normalized.
     * @return The normalized angle within the range of 0 to 360 degrees.
     * @implNote If the input angle is above double MAX_VALUE or below double MIN_VALUE, the function will not work as intended
     * due to overflow/underflow.
     */
    public static double normalizeAngle(double angle)
    {
        double normalizedAngle = angle % 360;
        if (normalizedAngle < 0) {
            normalizedAngle += 360;
        }
        return normalizedAngle;
    }

    /**
     * Normalizes an angle to be within the range of 0 to 360 degrees.
     * @param angle The angle as an Angle object to be normalized.
     * @return The normalized angle as an Angle object within the range of 0 to 360 degrees.
     * @implNote If the input angle is above double MAX_VALUE or below double MIN_VALUE, the function will not work as intended
     * due to overflow/underflow.
     */
    public static Angle normalizeAngle(Angle angle)
    {
        double angleDegrees = angle.in(Degrees);
        return Degrees.of(normalizeAngle(angleDegrees));
    }

    /**
     * Checks if two angles are equal within a specified tolerance.
     * @param a First angle in degrees. (Positive or negative)
     * @param b Second angle in degrees. (Positive or negative)
     * @param tolerance Allowed difference between the angles. (In degrees, non-negative)
     */
    public static boolean anglesEqual(double a, double b, double tolerance) {
        if (tolerance < 0) {
            throw new IllegalArgumentException("Tolerance must be non-negative");
        }
        double diff = a - b;
        if (diff < 0) {
            diff = -diff; // Absolute value
        }
        return diff < tolerance;
    }

    /**
     * Checks if two angles are equal within a specified tolerance.
     * @param a First angle as an Angle object. (Positive or negative)
     * @param b Second angle as an Angle object. (Positive or negative)
     * @param tolerance Allowed difference between the angles as an Angle object. (Non-negative)
     */
    public static boolean anglesEqual(Angle a, Angle b, Angle tolerance) {
        return anglesEqual(a.in(Degrees), b.in(Degrees), tolerance.in(Degrees));
    }

    /**
     * Checks if two angles are equal within a specified tolerance.
     * @param a First angle as an Angle object. (Positive or negative)
     * @param b Second angle as an Angle object. (Positive or negative)
     * @param tolerance Allowed difference between the angles in degrees. (Non-negative)
     */
    public static boolean anglesEqual(Angle a, Angle b, double tolerance) {
        return anglesEqual(a.in(Degrees), b.in(Degrees), tolerance);
    }

    public static short getVersionYear() {
        return (short) ((VERSION >> 48) & 0xFFFF); // Top 16 bits
    }
    
    public static byte getVersionMonth() {
        return (byte) ((VERSION >> 40) & 0xFF);    // Next 8 bits
    }
    
    public static byte getVersionDay() {
        return (byte) ((VERSION >> 32) & 0xFF);    // Next 8 bits
    }
    
    public static int getVersionTFT() {
        return (int) (VERSION & 0xFFFFFFFFL);      // Bottom 32 bits
    }
    
    /** 
     * Returns the main version as an integer in the format YYYYMMDD 
     */
    public static int getVersion()
    {
        // Combine year, month, and day into YYYYMMDD format
        return (int) (VERSION >> 32);
    }
    
    public static long getVersionFull()
    {
        return VERSION;
    }

    /**
     * Wraps an angle in degrees to the range (-180, 180]. Useful for computing controller errors.
     * @param angle Angle in degrees (any magnitude)
     * @return Wrapped angle in (-180, 180]
     */
    public static double wrapAngleMinus180To180(double angle) {
        double wrapped = ((angle + 180.0) % 360.0 + 360.0) % 360.0 - 180.0; // (-180, 180]
        // Convert -180 (exclusive preference) to 180 for consistency with many FRC conventions
        return wrapped == -180.0 ? 180.0 : wrapped;
    }

    /**
     * Returns the minimal signed angular difference (target - current) in degrees in the range (-180, 180].
     * @param current Current angle in degrees.
     * @param target Target angle in degrees.
     * @return Minimal signed difference to rotate from current to target.
     */
    public static double angleDelta(double current, double target) {
        return wrapAngleMinus180To180(target - current);
    }

    /**
     * Generic wrapped difference for any wrap period (e.g. 360 for degrees, 1.0 for normalized turns).
     * Result lies in (-wrap/2, wrap/2].
     * @param current Current value.
     * @param target Target value.
     * @param wrap The wrap size (must be positive).
     * @return Minimal signed difference.
     */
    public static double wrappedDelta(double current, double target, double wrap) {
        if (wrap <= 0) throw new IllegalArgumentException("wrap must be positive");
        double diff = (target - current) % wrap;
        diff = (diff + wrap) % wrap; // [0, wrap)
        if (diff > wrap / 2.0) diff -= wrap; // (-wrap/2, wrap/2]
        return diff;
    }

    /**
     * Maps a value from one range to another, optionally clamping to the input range first.
     * @param value Input value.
     * @param inMin Input range minimum.
     * @param inMax Input range maximum (must differ from inMin).
     * @param outMin Output range minimum.
     * @param outMax Output range maximum.
     * @param clampInput Whether to clamp the input value to [inMin, inMax] before mapping.
     * @return Mapped value in output range.
     */
    public static double mapRange(double value, double inMin, double inMax, double outMin, double outMax, boolean clampInput) {
        if (inMin == inMax) throw new IllegalArgumentException("Input range cannot be zero");
        double v = value;
        if (clampInput) {
            if (inMin < inMax) {
                if (v < inMin) v = inMin; else if (v > inMax) v = inMax;
            } else { // reversed range
                if (v > inMin) v = inMin; else if (v < inMax) v = inMax;
            }
        }
        double t = (v - inMin) / (inMax - inMin); // could be outside 0..1 if !clampInput
        return outMin + t * (outMax - outMin);
    }

    /**
     * If value is within tolerance of target, snaps to target. Helpful to null tiny PID errors.
     * @param value Current value.
     * @param target Target value.
     * @param tolerance Non-negative tolerance.
     * @return target if |value-target| <= tolerance else value.
     */
    public static double snapToIfClose(double value, double target, double tolerance) {
        if (tolerance < 0) throw new IllegalArgumentException("tolerance must be non-negative");
        return Math.abs(value - target) <= tolerance ? target : value;
    }

    /**
     * Axis shaping commonly used for driver controls: applies deadband then blends linear & cubic response.
     * Not a duplicate of WPILib's applyDeadband because it also performs shaping.
     * @param value Raw axis in [-1,1].
     * @param deadband Deadband in [0,1). Values whose magnitude <= deadband become 0.
     * @param cubicWeight Blend factor in [0,1]; 0 = linear, 1 = cubic, 0.5 = 50/50.
     * @return Shaped axis in [-1,1].
     */
    public static double shapeAxis(double value, double deadband, double cubicWeight) {
        if (deadband < 0 || deadband >= 1) throw new IllegalArgumentException("deadband must be in [0,1)");
        if (cubicWeight < 0 || cubicWeight > 1) throw new IllegalArgumentException("cubicWeight must be in [0,1]");
        double magnitude = Math.abs(value);
        if (magnitude <= deadband) return 0.0;
        double sign = Math.signum(value);
        // scale to 0..1 after deadband removal
        double scaled = (magnitude - deadband) / (1.0 - deadband);
        double linear = scaled;
        double cubic = scaled * scaled * scaled;
        double blended = (1 - cubicWeight) * linear + cubicWeight * cubic;
        return blended * sign;
    }

    /**
     * Rotates a 2D vector (x,y) by angleDegrees (counter-clockwise math convention) and returns new array [x', y'].
     * @param x X component.
     * @param y Y component.
     * @param angleDegrees Angle in degrees CCW.
     * @return Rotated vector.
     */
    public static double[] rotate2D(double x, double y, double angleDegrees) {
        double rad = Math.toRadians(angleDegrees);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        return new double[] { x * cos - y * sin, x * sin + y * cos };
    }

    /**
     * Converts motor/encoder rotations to linear distance (meters) given wheel diameter and gear ratio.
     * Assumes gearRatio = motorRotations / wheelRotations.
     * @param motorRotations Rotations measured at the motor/encoder.
     * @param wheelDiameterMeters Wheel diameter in meters.
     * @param gearRatio Motor rotations per single wheel rotation (> 0).
     * @return Linear distance in meters.
     */
    public static double rotationsToMeters(double motorRotations, double wheelDiameterMeters, double gearRatio) {
        if (gearRatio <= 0) throw new IllegalArgumentException("gearRatio must be positive");
        double wheelRotations = motorRotations / gearRatio;
        double circumference = Math.PI * wheelDiameterMeters;
        return wheelRotations * circumference;
    }

    /**
     * Inverse of rotationsToMeters.
     * @param meters Linear distance traveled.
     * @param wheelDiameterMeters Wheel diameter in meters.
     * @param gearRatio Motor rotations per one wheel rotation (> 0).
     * @return Motor/encoder rotations.
     */
    public static double metersToRotations(double meters, double wheelDiameterMeters, double gearRatio) {
        if (gearRatio <= 0) throw new IllegalArgumentException("gearRatio must be positive");
        double circumference = Math.PI * wheelDiameterMeters;
        if (circumference == 0) throw new IllegalArgumentException("wheelDiameterMeters must be > 0");
        double wheelRotations = meters / circumference;
        return wheelRotations * gearRatio;
    }

    /**
     * RPM to radians per second.
     */
    public static double rpmToRadPerSec(double rpm) { return rpm * (2.0 * Math.PI) / 60.0; }

    /**
     * Radians per second to RPM.
     */
    public static double radPerSecToRPM(double radPerSec) { return radPerSec * 60.0 / (2.0 * Math.PI); }

    /**
     * Simple moving average convenience builder.
     * @param windowSize Number of samples (>=1)
     * @return New RollingAverage instance.
     */
    public static RollingAverage rollingAverage(int windowSize) { return new RollingAverage(windowSize); }

    /**
     * Exponential moving average convenience builder.
     * @param alpha Smoothing factor in (0,1]; closer to 1 = react faster.
     * @return New ExponentialMovingAverage instance.
     */
    public static ExponentialMovingAverage ema(double alpha) { return new ExponentialMovingAverage(alpha); }

    /**
     * Rate limiter convenience builder (independent up/down rates).
     * @param maxRateIncrease Max increase per second.
     * @param maxRateDecrease Max decrease per second.
     * @param initialValue Starting value.
     */
    public static RateLimiter rateLimiter(double maxRateIncrease, double maxRateDecrease, double initialValue) {
        return new RateLimiter(maxRateIncrease, maxRateDecrease, initialValue);
    }

    /**
     * Mirrors value about the midpoint of [min,max]. (e.g., mirrorInRange(2,0,10)=8)
     * Useful for symmetry operations when generating mirrored autonomous points.
     */
    public static double mirrorInRange(double value, double min, double max) {
        double mid = (min + max) / 2.0;
        return mid - (value - mid);
    }

    /**
     * Returns true if value is between bounds inclusive regardless of order of min/max supplied.
     */
    public static boolean betweenInclusive(double value, double a, double b) {
        double min = Math.min(a, b); double max = Math.max(a, b);
        return value >= min && value <= max;
    }

    /**
     * Computes a running mean and variance (Welford) in a compact helper.
     * Provided here as a static inner class for rare debugging scenarios.
     */
    public static final class RunningStats {
        private long n = 0;
        private double mean = 0;
        private double m2 = 0;
        public void add(double x) {
            n++;
            double delta = x - mean;
            mean += delta / n;
            double delta2 = x - mean;
            m2 += delta * delta2;
        }
        public long count() { return n; }
        public double mean() { return mean; }
        public double variance() { return n > 1 ? m2 / (n - 1) : 0.0; }
        public double stdDev() { return Math.sqrt(variance()); }
        public void reset() { n = 0; mean = 0; m2 = 0; }
    }


}
