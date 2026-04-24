package com.smartcampus.resource;

import com.smartcampus.DataStore;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.exception.SensorNotFoundException;
import com.smartcampus.model.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Part 3 - Sensor Operations
 * Handles /api/v1/sensors and delegates /api/v1/sensors/{id}/readings
 * to SensorReadingResource via a Sub-Resource Locator.
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final Map<String, com.smartcampus.model.Room> rooms = DataStore.getRooms();
    private final Map<String, Sensor> sensors = DataStore.getSensors();

    /**
     * Part 3.2 - GET all sensors, with optional ?type= filter
     */
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> result = new ArrayList<>(sensors.values());

        if (type != null && !type.trim().isEmpty()) {
            result = result.stream()
                    .filter(s -> s.getType().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
        }

        return Response.ok(result).build();
    }

    /**
     * Part 3.1 - POST register a new sensor
     * Validates that the roomId in the body actually exists.
     * Throws LinkedResourceNotFoundException → 422 Unprocessable Entity.
     */
    @POST
    public Response createSensor(Sensor sensor) {
        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorBody("Sensor 'id' is required."))
                    .build();
        }
        if (sensors.containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(errorBody("Sensor with id '" + sensor.getId() + "' already exists."))
                    .build();
        }

        // Validate the roomId foreign key
        if (sensor.getRoomId() == null || !rooms.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                "The roomId '" + sensor.getRoomId() + "' does not exist. " +
                "Please create the room first before assigning sensors to it."
            );
        }

        if (sensor.getStatus() == null) {
            sensor.setStatus("ACTIVE");
        }

        sensors.put(sensor.getId(), sensor);
        rooms.get(sensor.getRoomId()).getSensorIds().add(sensor.getId());
        DataStore.getSensorReadings().put(sensor.getId(), new ArrayList<>());

        return Response.status(Response.Status.CREATED)
                .header("Location", "/api/v1/sensors/" + sensor.getId())
                .entity(sensor)
                .build();
    }

    /**
     * GET a single sensor by ID
     */
    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(errorBody("Sensor '" + sensorId + "' not found."))
                    .build();
        }
        return Response.ok(sensor).build();
    }

    /**
     * Part 4.1 - Sub-Resource Locator
     * Throws SensorNotFoundException (custom) → cleanly mapped to 404 JSON.
     * Do NOT throw NotFoundException here — it gets swallowed by GlobalExceptionMapper.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        Sensor sensor = sensors.get(sensorId);
        if (sensor == null) {
            throw new SensorNotFoundException("Sensor '" + sensorId + "' not found.");
        }
        return new SensorReadingResource(sensor);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Map<String, String> errorBody(String message) {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("status", "error");
        map.put("message", message);
        return map;
    }
}
