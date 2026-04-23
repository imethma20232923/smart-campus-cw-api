package com.smartcampus.resource;

import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.repository.DataStore;

import com.smartcampus.exception.ResourceNotFoundException;


import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Path("/readings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // 🔹 GET all readings for this sensor
    @GET
    public List<SensorReading> getReadings() {
        return DataStore.readings.getOrDefault(sensorId, new ArrayList<>());
    }

    // 🔹 POST new reading
    @POST
    public Response addReading(SensorReading reading) {

        DataStore.readings
                .computeIfAbsent(sensorId, k -> new ArrayList<>())
                .add(reading);


        Sensor sensor = DataStore.sensors.get(sensorId);

        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor not found");
        }
        if (sensor != null) {
            sensor.setCurrentValue(reading.getValue());
        }

        return Response.status(Response.Status.CREATED)
                .entity(reading)
                .build();
    }
}