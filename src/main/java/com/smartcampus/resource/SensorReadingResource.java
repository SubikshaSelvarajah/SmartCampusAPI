package com.smartcampus.resource;

import com.smartcampus.DataStore;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Part 4 - Sub-Resource for Sensor Readings
 *
 * This class is NOT registered directly with JAX-RS. It is instantiated
 * by the Sub-Resource Locator in SensorResource:
 *   @Path("/{sensorId}/readings")
 *   public SensorReadingResource getReadingResource(...) { ... }
 *
 * Benefit: Complex APIs can delegate nested logic to dedicated classes,
 * keeping each class small, focused, and testable.
 */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final Sensor sensor;
    private final Map<String, List<SensorReading>> allReadings = DataStore.getSensorReadings();

    public SensorReadingResource(Sensor sensor) {
        this.sensor = sensor;
    }

    /**
     * Part 4.2 - GET all readings for this sensor (reading history)
     */
    @GET
    public Response getReadings() {
        List<SensorReading> readings = allReadings.getOrDefault(sensor.getId(), new ArrayList<>());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("sensorId", sensor.getId());
        response.put("sensorType", sensor.getType());
        response.put("totalReadings", readings.size());
        response.put("readings", readings);

        return Response.ok(response).build();
    }

    /**
     * Part 4.2 - POST a new reading for this sensor
     *
     * Part 5.3 - State Constraint: If the sensor is in MAINTENANCE,
     * throw SensorUnavailableException → 403 Forbidden.
     *
     * Side Effect: Updates the parent sensor's currentValue to match
     * the new reading, keeping data consistent across the API.
     */
    @POST
    public Response addReading(SensorReading reading) {
        // Part 5.3: Block readings for sensors under maintenance
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "Sensor '" + sensor.getId() + "' is currently under MAINTENANCE " +
                "and cannot accept new readings."
            );
        }
        if ("OFFLINE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "Sensor '" + sensor.getId() + "' is OFFLINE and cannot record readings."
            );
        }

        // Create a proper reading with UUID and timestamp
        SensorReading newReading = new SensorReading(reading.getValue());

        // Store the reading
        allReadings.computeIfAbsent(sensor.getId(), k -> new ArrayList<>()).add(newReading);

        // Side effect: update parent sensor's currentValue
        sensor.setCurrentValue(newReading.getValue());
        DataStore.getSensors().put(sensor.getId(), sensor);

        return Response.status(Response.Status.CREATED)
                .entity(newReading)
                .build();
    }
}
