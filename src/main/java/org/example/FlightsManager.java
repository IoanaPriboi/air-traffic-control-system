package org.example;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

public class FlightsManager {
    // Folosesc HashMap ca sa fie cat mai eficienta cautarea unei piste
    // Folosesc 2 HasMap-uri diferite pentru avioanele wide, respectiv pentru cele narrow, pentru a evita warning-urile la cast-uri
    private final HashMap<String, Runway<WideBodyAirplane>> wideRunways = new HashMap<>();
    private final HashMap<String, Runway<NarrowBodyAirplane>> narrowRunways = new HashMap<>();

    // Folosesc un HashMap cu toate avioanele, pentru a putea afisa informatii si despre zborurile care au aterizat/au decolat
    private final HashMap<String, Airplane> airplanes = new HashMap<>();

    public void addRunwayInUse(String[] parts) {
        LocalTime timestamp = LocalTime.parse(parts[0], DateTimeFormatter.ofPattern("HH:mm:ss"));
        String runwayId = parts[2];
        String runwayUsage = parts[3];
        String acceptedPlaneType = parts[4];

        if (acceptedPlaneType.equals("wide body")) {
            Runway<WideBodyAirplane> runway1 = new Runway<>(runwayId, runwayUsage, timestamp);
            wideRunways.put(runwayId, runway1);
        } else if (acceptedPlaneType.equals("narrow body")) {
            Runway<NarrowBodyAirplane> runway1 = new Runway<>(runwayId, runwayUsage, timestamp);
            narrowRunways.put(runwayId, runway1);
        }
    }

    public void allocatePlane(String[] parts) throws IncorrectRunwayException {
        String planeType = parts[2];
        String planeModel = parts[3];
        String flightId = parts[4];
        String departureLocation = parts[5];
        String arrivalLocation = parts[6];
        LocalTime desiredTime = LocalTime.parse(parts[7], DateTimeFormatter.ofPattern("HH:mm:ss"));
        String runwayId = parts[8];

        // Verific daca zborul are o urgenta
        boolean hasEmergency = parts.length > 9 && parts[9].equals("urgent");

        // Verific daca avionul vrea sa decoleze sau sa aterizeze (se garanteaza ca una dintre locatii e Bucharest)
        AirplaneStatus airplaneStatus = departureLocation.equals("Bucharest")
                ? AirplaneStatus.WAITING_FOR_TAKEOFF
                : AirplaneStatus.WAITING_FOR_LANDING;

        // Adaug avionul in pista specifica pentru tipul sau (wide sau narrow)
        if (planeType.equals("wide body")) {
            Runway<WideBodyAirplane> runway = wideRunways.get(runwayId);
            WideBodyAirplane airplane = new WideBodyAirplane(planeModel, flightId, departureLocation, arrivalLocation, desiredTime, airplaneStatus, hasEmergency);
            allocatePlaneGeneric(runway, airplane);
        } else if (planeType.equals("narrow body")) {
            Runway<NarrowBodyAirplane> runway = narrowRunways.get(runwayId);
            NarrowBodyAirplane airplane = new NarrowBodyAirplane(planeModel, flightId, departureLocation, arrivalLocation, desiredTime, airplaneStatus, hasEmergency);
            allocatePlaneGeneric(runway, airplane);
        }
    }

    public <T extends Airplane> void allocatePlaneGeneric(Runway<T> runway, T airplane) throws IncorrectRunwayException {
        // Verific daca exista pista
        if (runway == null) {
            System.out.println("No runway found for the given ID.");
            return;
        }

        // Adaug avionul in coada pistei
        runway.addAirplane(airplane);

        // Adaug avionul in Map-ul universal, cu toate avioanele
        airplanes.put(airplane.getFlightId(), airplane);
    }


    public String getFlightInfo(String[] parts) {
        LocalTime timestamp = LocalTime.parse(parts[0], DateTimeFormatter.ofPattern("HH:mm:ss"));
        String flightId = parts[2];

        // Caut avionul pe baza id-ului zborului
        Airplane airplane = airplanes.get(flightId);

        if (airplane == null) {
            return null;
        }

        return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")) + " | " + airplane;
    }

    public String getRunwayInfo(String[] parts) throws IOException {
        String runwayId = parts[2];
        LocalTime timestamp = LocalTime.parse(parts[0], DateTimeFormatter.ofPattern("HH:mm:ss"));
        
        // Caut pista cu id-ul dat
        Runway<?> runway = getRunway(runwayId);

        // Verific daca pista este disponibila la momentul timestamp
        if (runway.isAvailable(timestamp)) {
            runway.setStatus(RunwayStatus.FREE);
        } else {
            runway.setStatus(RunwayStatus.OCCUPIED);
        }

        return runway.getDescription().trim();
    }

    public void permissionForManeuver(String[] parts) throws UnavailableRunwayException {
        String runwayId = parts[2];
        LocalTime timestamp = LocalTime.parse(parts[0], DateTimeFormatter.ofPattern("HH:mm:ss"));
        Airplane airplane;

        // Caut pista cu id-ul dat
        Runway<?> runway = getRunway(runwayId);

        // Extrag primul avion din coada pistei
        airplane = runway.getAirplane(timestamp);

        if (airplane == null) {
            System.out.println("No flights scheduled for this runway.");
            return;
        }

        // Modific statusul avionului, ora la care a aterizat/decolat si modific
        if (airplane.getStatus().equals(AirplaneStatus.WAITING_FOR_TAKEOFF)) {
            airplane.setStatus(AirplaneStatus.DEPARTED);
            airplane.setActualTime(timestamp);

            runway.setAvailableAt(timestamp.plusMinutes(5));
        } else if (airplane.getStatus().equals(AirplaneStatus.WAITING_FOR_LANDING)) {
            airplane.setStatus(AirplaneStatus.LANDED);
            airplane.setActualTime(timestamp);

            runway.setAvailableAt(timestamp.plusMinutes(10));
        }
    }

    public Runway<?> getRunway(String runwayId) {
        Runway<?> runway = wideRunways.get(runwayId);
        if (runway == null) {
            runway = narrowRunways.get(runwayId);
        }
        return runway;
    }
}

