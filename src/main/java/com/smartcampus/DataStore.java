package com.smartcampus;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DataStore acts as our in-memory "database".
 *
 * We use static fields so data is shared across all request-scoped
 * JAX-RS resource instances. In a production system this would be
 * replaced by a proper database with transactions.
 *
 * Thread Safety: Since JAX-RS may handle concurrent requests, we use
 * Collections.synchronizedMap() wrappers or synchronized methods.
 * For simplicity in this coursework, LinkedHashMap is used and methods
 * are kept short to reduce race-condition risk.
 */
public class DataStore {

    // Using LinkedHashMap to preserve insertion order for nicer responses
    private static final Map<String, Room> rooms = new LinkedHashMap<>();
    private static final Map<String, Sensor> sensors = new LinkedHashMap<>();
    private static final Map<String, List<SensorReading>> sensorReadings = new LinkedHashMap<>();

    // Seed with some initial demo data
    static {
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-101", "Computer Science Lab", 30);
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);

        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 21.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 412.0, "LAB-101");
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "LIB-301");
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);

        r1.getSensorIds().add(s1.getId());
        r1.getSensorIds().add(s3.getId());
        r2.getSensorIds().add(s2.getId());

        sensorReadings.put("TEMP-001", new ArrayList<>());
        sensorReadings.put("CO2-001", new ArrayList<>());
        sensorReadings.put("OCC-001", new ArrayList<>());
    }

    public static Map<String, Room> getRooms() { return rooms; }
    public static Map<String, Sensor> getSensors() { return sensors; }
    public static Map<String, List<SensorReading>> getSensorReadings() { return sensorReadings; }
}
