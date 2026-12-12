package com.parking.parkinglot.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activates Jakarta REST (JAX-RS) in the application.
 * All REST endpoints are exposed under /resources, e.g. /ParkingLot-1.0-SNAPSHOT/resources/cars
 */
@ApplicationPath("/resources")
public class ParkingLotApplication extends Application {
}
