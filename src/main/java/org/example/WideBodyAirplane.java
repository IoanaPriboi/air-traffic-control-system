package org.example;

import java.time.LocalTime;

public class WideBodyAirplane extends Airplane {

    public WideBodyAirplane(String model, String flightId, String departureLocation, String arrivalLocation,
                              LocalTime actualTime, AirplaneStatus status, boolean hasEmergency) {
        super(model, flightId, departureLocation, arrivalLocation, actualTime, status, hasEmergency);
    }

    @Override
    public String toString() {
        return "Wide Body - " + super.toString();
    }
}
