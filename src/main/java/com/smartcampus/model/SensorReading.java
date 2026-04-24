package com.smartcampus.model;

import java.util.UUID;

/**
 * SensorReading POJO - a historical data point recorded by a sensor.
 */
public class SensorReading {

    private String id;        // UUID
    private long timestamp;   // Epoch milliseconds
    private double value;     // The recorded measurement

    public SensorReading() {}

    public SensorReading(double value) {
        this.id = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
        this.value = value;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}
