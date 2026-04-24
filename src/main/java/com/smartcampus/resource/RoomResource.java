package com.smartcampus.resource;

import com.smartcampus.DataStore;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Part 2 - Room Management
 * Handles all /api/v1/rooms endpoints
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final Map<String, Room> rooms = DataStore.getRooms();

    /**
     * Part 2.1 - GET all rooms
     * Returns full room objects (not just IDs), so the client has all data
     * without needing a second request per room.
     */
    @GET
    public Response getAllRooms() {
        List<Room> roomList = new ArrayList<>(rooms.values());
        return Response.ok(roomList).build();
    }

    /**
     * Part 2.1 - POST create a new room
     * Returns 201 Created with a Location header pointing to the new resource.
     */
    @POST
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorBody("Room 'id' is required."))
                    .build();
        }
        if (rooms.containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(errorBody("A room with id '" + room.getId() + "' already exists."))
                    .build();
        }

        // Initialise sensorIds list if null
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }

        rooms.put(room.getId(), room);

        return Response.status(Response.Status.CREATED)
                .header("Location", "/api/v1/rooms/" + room.getId())
                .entity(room)
                .build();
    }

    /**
     * Part 2.1 - GET a specific room by ID
     */
    @GET
    @Path("/{roomId}")
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(errorBody("Room with id '" + roomId + "' not found."))
                    .build();
        }
        return Response.ok(room).build();
    }

    /**
     * Part 2.2 - DELETE a room
     * Business Rule: Cannot delete a room that still has sensors assigned.
     * Throws RoomNotEmptyException → mapped to 409 Conflict by the ExceptionMapper.
     *
     * Idempotency: DELETE is idempotent. First call removes the room (200 OK).
     * Subsequent calls find nothing and return 404. The server state after
     * all calls is identical: the room does not exist.
     */
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(errorBody("Room with id '" + roomId + "' not found."))
                    .build();
        }

        // Block deletion if sensors are still assigned
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                "Cannot delete room '" + roomId + "'. It still has " +
                room.getSensorIds().size() + " sensor(s) assigned: " + room.getSensorIds()
            );
        }

        rooms.remove(roomId);
        return Response.ok(successBody("Room '" + roomId + "' successfully deleted.")).build();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private java.util.Map<String, String> errorBody(String message) {
        java.util.Map<String, String> map = new java.util.LinkedHashMap<>();
        map.put("status", "error");
        map.put("message", message);
        return map;
    }

    private java.util.Map<String, String> successBody(String message) {
        java.util.Map<String, String> map = new java.util.LinkedHashMap<>();
        map.put("status", "success");
        map.put("message", message);
        return map;
    }
}
