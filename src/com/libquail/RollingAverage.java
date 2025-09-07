package com.libquail;

/**
 * Simple fixed-size rolling (moving) average for doubles.
 * Not present in standard Java in this compact form and provides O(1) update.
 */
public class RollingAverage {
    private final double[] buffer;
    private int index = 0;
    private int count = 0;
    private double sum = 0.0;

    /**
     * @param windowSize Number of samples to average (>=1)
     */
    public RollingAverage(int windowSize) {
        if (windowSize <= 0) throw new IllegalArgumentException("windowSize must be >= 1");
        this.buffer = new double[windowSize];
    }

    /**
     * Adds a new sample and updates the rolling mean.
     */
    public void add(double sample) {
        if (count < buffer.length) {
            buffer[index] = sample;
            sum += sample;
            count++;
        } else {
            // subtract outgoing, add incoming
            double outgoing = buffer[index];
            sum -= outgoing;
            buffer[index] = sample;
            sum += sample;
        }
        index = (index + 1) % buffer.length;
    }

    /**
     * @return Current average (0 if no samples yet).
     */
    public double getAverage() { return count == 0 ? 0.0 : sum / count; }

    /**
     * @return True if the average is using a full window of samples.
     */
    public boolean isFull() { return count == buffer.length; }

    /**
     * Resets the buffer to empty state.
     */
    public void reset() {
        index = 0;
        count = 0;
        sum = 0.0;
        for (int i = 0; i < buffer.length; i++) buffer[i] = 0.0;
    }

    /**
     * @return Number of samples currently stored (<= window size).
     */
    public int size() { return count; }

    /**
     * @return Configured window size.
     */
    public int windowSize() { return buffer.length; }
}
