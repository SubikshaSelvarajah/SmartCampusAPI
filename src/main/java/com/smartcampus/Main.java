package com.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.net.URI;
import java.util.logging.Logger;

/**
 * Entry point — starts the embedded Grizzly HTTP server.
 *
 * Run with:   mvn exec:java
 * Or build:   mvn package  →  java -jar target/SmartCampusAPI.jar
 *
 * API available at:  http://localhost:8080/api/v1
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    public static final String BASE_URI = "http://localhost:8080/api/v1/";

    public static void main(String[] args) throws Exception {

        // Wire up our JAX-RS application into a ResourceConfig
        ResourceConfig config = ResourceConfig.forApplication(new SmartCampusApplication());

        // Start embedded Grizzly server — no Tomcat, no external server
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create(BASE_URI), config);

        LOGGER.info("==========================================");
        LOGGER.info(" Smart Campus API started successfully!");
        LOGGER.info(" Base URL : " + BASE_URI);
        LOGGER.info(" Discovery: http://localhost:8080/api/v1/");
        LOGGER.info(" Rooms    : http://localhost:8080/api/v1/rooms");
        LOGGER.info(" Sensors  : http://localhost:8080/api/v1/sensors");
        LOGGER.info(" Press CTRL+C to stop the server.");
        LOGGER.info("==========================================");

        // Keep running until Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.info("Shutting down Smart Campus API...");
            server.shutdownNow();
        }));

        Thread.currentThread().join();
    }
}
