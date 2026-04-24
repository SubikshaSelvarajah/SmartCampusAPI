package com.smartcampus;

import com.smartcampus.filter.LoggingFilter;
import com.smartcampus.exception.*;
import com.smartcampus.resource.DiscoveryResource;
import com.smartcampus.resource.RoomResource;
import com.smartcampus.resource.SensorResource;

import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

public class SmartCampusApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();

        // Resources
        classes.add(DiscoveryResource.class);
        classes.add(RoomResource.class);
        classes.add(SensorResource.class);

        // Exception Mappers (specific ones BEFORE the catch-all)
        classes.add(WebApplicationExceptionMapper.class);       // JAX-RS built-in exceptions (404 etc)
        classes.add(RoomNotEmptyExceptionMapper.class);         // 409
        classes.add(LinkedResourceNotFoundExceptionMapper.class); // 422
        classes.add(SensorUnavailableExceptionMapper.class);    // 403
        classes.add(SensorNotFoundExceptionMapper.class);       // 404 for sensors/readings
        classes.add(GlobalExceptionMapper.class);               // 500 catch-all — MUST BE LAST

        // Filters
        classes.add(LoggingFilter.class);

        return classes;
    }
}
