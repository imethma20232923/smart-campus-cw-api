package com.smartcampus.resource;

import com.smartcampus.model.Sensor;
import com.smartcampus.model.Room;
import com.smartcampus.repository.DataStore;
import com.smartcampus.exception.ResourceNotFoundException;


import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collection;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    // 🔹 GET all sensors
    @GET
    public Collection<Sensor> getSensors() {
        return DataStore.sensors.values();
    }

    // 🔹 POST create sensor
    @POST
    public Response createSensor(Sensor sensor) {

        if (sensor.getId() == null || sensor.getId().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Sensor ID is required")
                    .build();
        }

        if (sensor.getType() == null || sensor.getType().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Sensor type is required")
                    .build();
        }

        Room room = DataStore.rooms.get(sensor.getRoomId());

        if (room == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Room does not exist")
                    .build();
        }

        DataStore.sensors.put(sensor.getId(), sensor);

        // link sensor to room
        room.getSensorIds().add(sensor.getId());

        return Response.status(Response.Status.CREATED)
                .entity(sensor)
                .build();
    }

    // 🔹 GET sensor by ID
    @GET
    @Path("/{id}")
    public Response getSensor(@PathParam("id") String id) {

        Sensor sensor = DataStore.sensors.get(id);

        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor not found");
        }

        return Response.ok(sensor).build();
    }

    @PUT
    @Path("/{id}/reading")
    public Response updateReading(@PathParam("id") String id, java.util.Map<String, Double> body) {

        Sensor existing = DataStore.sensors.get(id);

        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Sensor not found")
                    .build();
        }

        Double value = body.get("currentValue");

        if (value == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("currentValue is required")
                    .build();
        }

        existing.setCurrentValue(value);

        return Response.ok(existing).build();
    }
    @Path("/{id}/readings")
    public SensorReadingResource getReadingResource(@PathParam("id") String id) {
        return new SensorReadingResource(id);
    }
    @GET
    @Path("/type/{type}")
    public Response getSensorsByType(@PathParam("type") String type) {

        return Response.ok(
                DataStore.sensors.values().stream()
                        .filter(s -> s.getType().equalsIgnoreCase(type))
                        .toList()
        ).build();
    }
}