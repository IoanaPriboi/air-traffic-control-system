package org.example;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public abstract class Airplane {
    private String model;
    private String flightId;
    private String departureLocation;
    private String arrivalLocation;
    private LocalTime desiredTime;
    private LocalTime actualTime;
    private AirplaneStatus status;
    private boolean hasEmergency;

    // Constructori
    public Airplane() {
    }

    public Airplane(String model, String flightId, String departureLocation, String arrivalLocation,
                    LocalTime desiredTime, AirplaneStatus status, boolean hasEmergency) {
        this.model = model;
        this.flightId = flightId;
        this.departureLocation = departureLocation;
        this.arrivalLocation = arrivalLocation;
        this.desiredTime = desiredTime;
        this.status = status;
        this.hasEmergency = hasEmergency;
    }

    // Gettere si settere
    public String getFlightId() {
        return flightId;
    }

    public LocalTime getDesiredTime() {
        return desiredTime;
    }

    public void setActualTime(LocalTime actualTime) {
        this.actualTime = actualTime;
    }

    public AirplaneStatus getStatus() {
        return status;
    }

    public void setStatus(AirplaneStatus status) {
        this.status = status;
    }

    public boolean getHasEmergency() {
        return hasEmergency;
    }

    @Override
    public String toString() {
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        return  model + " - " + flightId + " - " +
                departureLocation + " - " + arrivalLocation + " - " +
                status + " - " + desiredTime.format(timeFormatter) +
                (actualTime != null ? " - " + actualTime.format(timeFormatter) : "");
    }
}
