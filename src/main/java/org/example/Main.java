package org.example;

import java.io.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Verific daca s-a dat ca argument numele testului
        if (args.length != 1) {
            System.out.println("Error: Please specify a file name as argument.");
            return;
        }

        // Citesc numele testului si deschid fisierul de intrare corespunzator testului
        String testName = args[0];
        String inputFilePath = "src/main/resources/" + testName + "/input.in";
        File inputFile = new File(inputFilePath);

        // Creez un obiect de tip FlightsManager si citesc comenzile din fisier
        FlightsManager flightsManager = new FlightsManager();
        PrintWriter pw = null;
        Scanner scanner = null;
        try {
            scanner = new Scanner(inputFile);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(" - ");                 // Folosesc split pentru a separa toate partile unei comezi
                String command = parts[1];                          // Extrag comanda propriu-zisa
                LocalTime timestamp = LocalTime.parse(parts[0]);    // Extrag timestamp-ul

                switch (command) {
                    case "add_runway_in_use":
                        flightsManager.addRunwayInUse(parts);
                        break;

                    case "allocate_plane":
                        try {
                            flightsManager.allocatePlane(parts);
                        } catch (IncorrectRunwayException e) {
                            String outputExceptionFilePath = "src/main/resources/" + testName + "/board_exceptions.out";
                            pw = new PrintWriter(new FileWriter(outputExceptionFilePath, true));

                            pw.println(timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")) +
                                    " | The chosen runway for allocating the plane is incorrect");
                            pw.close();
                        }
                        break;

                    case "permission_for_maneuver":
                        try {
                            flightsManager.permissionForManeuver(parts);
                        } catch (UnavailableRunwayException e) {
                            String outputExceptionFilePath = "src/main/resources/" + testName + "/board_exceptions.out";
                            pw = new PrintWriter(new FileWriter(outputExceptionFilePath, true));

                            pw.println(timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                                    + " | The chosen runway for maneuver is currently occupied");

                            pw.close();
                        }
                        break;

                    case "runway_info":
                        String runwayInfo = flightsManager.getRunwayInfo(parts);
                        if (runwayInfo == null) {
                            System.out.println("No runway info found.");
                            break;
                        }
                        String runwayId = parts[2];
                        String outputRunwayPath = "src/main/resources/" + testName + "/runway_info_" + runwayId
                                + "_" + timestamp.format(DateTimeFormatter.ofPattern("HH-mm-ss")) + ".out";

                        pw = new PrintWriter(new FileWriter(outputRunwayPath, true));
                        pw.println(runwayInfo);
                        pw.close();
                        break;

                    case "flight_info":
                        String flightInfo = flightsManager.getFlightInfo(parts);
                        if (flightInfo == null) {
                            System.out.println("No flight info found.");
                            break;
                        }

                        String outputFlightPath = "src/main/resources/" + testName + "/flight_info.out";
                        pw = new PrintWriter(new FileWriter(outputFlightPath, true));
                        pw.println(flightInfo);
                        pw.close();
                        break;

                    case "exit":
                        scanner.close();
                        return;

                    default:
                        System.out.println("Error: Invalid command.");
                }
            }

        } catch (IOException e) {
            System.out.println("Encountered IOException.");
        } finally {
            if (scanner != null) {
                scanner.close();
            }

            if (pw != null) {
                pw.close();
            }
        }
    }
}
