package com.libquail;

/**
 * A simple rate limiter (slew limiter) with independent up and down rates.
 * Similar to WPILib's SlewRateLimiter but allows separate increase/decrease constraints.
 */
public class RateLimiter {
    private final double maxRateUp;     // units per second
    private final double maxRateDown;   // units per second (positive magnitude)
    private double value;
    private boolean first = true;

    /**
     * @param maxRateUp Maximum allowed increase per second (>=0)
     * @param maxRateDown Maximum allowed decrease per second (>=0). Applied to negative direction.
     * @param initialValue Starting value.
     */
    public RateLimiter(double maxRateUp, double maxRateDown, double initialValue) {
        if (maxRateUp < 0 || maxRateDown < 0) throw new IllegalArgumentException("rates must be >= 0");
        this.maxRateUp = maxRateUp;
        this.maxRateDown = maxRateDown;
        this.value = initialValue;
        this.first = false;
    }

    /**
     * Convenience symmetrical ctor.
     */
    public RateLimiter(double maxRate, double initialValue) {
        this(maxRate, maxRate, initialValue);
    }

    /**
     * Applies rate limiting toward a target using the given time step.
     * @param target Desired target value.
     * @param dtSeconds Delta time in seconds (>=0)
     * @return Updated limited value.
     */
    public double calculate(double target, double dtSeconds) {
        if (dtSeconds < 0) throw new IllegalArgumentException("dtSeconds must be >= 0");
        if (first) { // lazily init if constructed with default ctor in future - Nathan H
            value = target;
            first = false;
            return value;
        }
        double delta = target - value;
        double maxIncrease = maxRateUp * dtSeconds;
        double maxDecrease = maxRateDown * dtSeconds;
        if (delta > maxIncrease) delta = maxIncrease;
        else if (delta < -maxDecrease) delta = -maxDecrease;
        value += delta;
        return value;
    }

    /**
     * Jumps immediately to target (no limiting next call picks up from here).
     */
    public void forceSet(double newValue) { this.value = newValue; this.first = false; }

    public double get() { return value; }
}
