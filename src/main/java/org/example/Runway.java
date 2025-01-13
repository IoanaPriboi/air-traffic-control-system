package org.example;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.PriorityQueue;

/*
 * O pista poate fi fie de decolare, fie de aterizare
 *
 */
public class Runway<T extends Airplane> {
    private String id;
    private String usage;
    private LocalTime availableAt;
    private RunwayStatus status;         // FREE sau OCCUPIED

    // Mentine in mod eficient ordinea de decolare/aterizare a avioanelor
    private PriorityQueue<T> airplanes;

    // Consctructori
    public Runway() {

    }

    public Runway(String id, String usage, LocalTime availableAt) {
        this.id = id;
        this.usage = usage;
        this.availableAt = availableAt;     // Momentul in care pista devine utilizabila
        this.status = RunwayStatus.FREE;    // Initial pista e libera

        // Verifica tipul de pista si seteaza comparatorul corespunzator
        if (usage.equals("landing")) {
            this.airplanes = new PriorityQueue<>(landingComparator());
        } else {
            this.airplanes = new PriorityQueue<>(takeoffComparator());
        }
    }

    // Gettere si settere
    public PriorityQueue<T> getAirplanes() {
        return airplanes;
    }

    public void setAvailableAt(LocalTime availableAt) {
        this.availableAt = availableAt;
    }

    public void setStatus(RunwayStatus status) {
        this.status = status;
    }

    // Verifica daca pista este utilizabila la momentul timestamp
    public boolean isAvailable(LocalTime timestamp) {
        return availableAt.isBefore(timestamp);
    }

    // Adauga un avion in colectie (coada)
    public void addAirplane(T airplane) throws IncorrectRunwayException {
        if (this.usage.equals("landing") &&
                airplane.getStatus().equals(AirplaneStatus.WAITING_FOR_TAKEOFF)) {
            throw new IncorrectRunwayException();
        }
        
        if (this.usage.equals("takeoff") &&
                airplane.getStatus().equals(AirplaneStatus.WAITING_FOR_LANDING)) {
            throw new IncorrectRunwayException();
        }

        airplanes.offer(airplane);
    }

    // Extrage primul avion ca prioritate din coada
    public Airplane getAirplane(LocalTime timestamp) throws UnavailableRunwayException {
        if (!this.isAvailable(timestamp)) {
            throw new UnavailableRunwayException();
        }

        return this.airplanes.poll();
    }

    // Returneaza descrierea pistei (asa cum scrie in enunt)
    @Override
    public String toString() {
        StringBuilder description = new StringBuilder(id + '\n');

        PriorityQueue<?> airplanes = new PriorityQueue<>(this.getAirplanes());
        while (airplanes.peek() != null) {
            Airplane airplane = (Airplane) airplanes.poll();
            description.append(airplane).append('\n');
        }

        return description.toString();
    }

    // Returneaza descrierea pistei asa cum se cere pentru comanda runway_info
    public String getDescription() {
        StringBuilder description = new StringBuilder(id + " - " + status + '\n');

        PriorityQueue<?> airplanes = new PriorityQueue<>(this.airplanes);
        while (airplanes.peek() != null) {
            Airplane airplane = (Airplane) airplanes.poll();
            description.append(airplane).append('\n');
        }

        return description.toString();
    }

    // Comparatori
    private Comparator<T> takeoffComparator() {
        return (a1, a2) -> a1.getDesiredTime().compareTo(a2.getDesiredTime());
    }

    private Comparator<T> landingComparator() {
        return (a1, a2) -> {
            if (a1.getHasEmergency() && !a2.getHasEmergency()) {
                return -1;
            }

            if (!a1.getHasEmergency() && a2.getHasEmergency()) {
                return 1;
            }

            return a1.getDesiredTime().compareTo(a2.getDesiredTime());
        };
    }


}
