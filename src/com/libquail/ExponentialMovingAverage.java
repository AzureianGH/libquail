package com.libquail;

/**
 * Exponential Moving Average (EMA) filter for smoothing noisy measurements.
 * EMA_n = alpha * x_n + (1-alpha) * EMA_{n-1}
 */
public class ExponentialMovingAverage {
    private final double alpha; // smoothing factor in (0,1]
    private boolean initialized = false;
    private double value = 0.0;

    /**
     * @param alpha Smoothing factor in (0,1]; closer to 1 => more responsive.
     */
    public ExponentialMovingAverage(double alpha) {
        if (!(alpha > 0 && alpha <= 1)) throw new IllegalArgumentException("alpha must be in (0,1]");
        this.alpha = alpha;
    }

    /**
     * Adds a new sample and updates the filtered value.
     * @param sample New raw measurement.
     * @return Updated EMA value.
     */
    public double add(double sample) {
        if (!initialized) {
            value = sample;
            initialized = true;
        } else {
            value = alpha * sample + (1 - alpha) * value;
        }
        return value;
    }

    /**
     * @return Current EMA value (0 until first sample is added).
     */
    public double get() { return value; }

    /**
     * @return True if at least one sample has been added.
     */
    public boolean isInitialized() { return initialized; }

    /** Reset back to uninitialized state. */
    public void reset() { initialized = false; value = 0.0; }
}
