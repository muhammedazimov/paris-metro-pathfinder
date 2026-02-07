import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

@SuppressWarnings("ALL")
public class Main {
    static boolean testFlag;

    public static void main(String[] args) {

        // Creating Alist for storing datas
        ListInterface<String> stopDatas = new AList<>();
        try {
            Scanner scanner = new Scanner(new File("Paris_RER_Metro_v2.csv"));// Reading file
            boolean flag = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                String[] splitByComa = line.split(",");// Split by "," in file

                if (flag) {
                    for (String s : splitByComa) {
                        stopDatas.add(s); // Adding data from file
                    }
                }
                flag = true;

            }

            scanner.close(); // Close File
        } catch (IOException e) {
            System.out.println("File Not Found!   " + e.getMessage());

        }
        // Creating AList for storing datas from test.csv
        ListInterface<String> testList = new AList<>();
        try {
            Scanner scanner = new Scanner(new File("Test100.csv"));// Reading file
            boolean flag = false;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                String[] splitByComa = line.split(",");// Split by "," in file

                if (flag) {
                    for (String s : splitByComa) {
                        testList.add(s); // Adding data from file
                    }
                }
                flag = true;

            }

            scanner.close(); // Close File
        } catch (IOException e) {
            System.out.println("File Not Found!   " + e.getMessage());

        }
        String testOrigin;
        String testDestination;
        String testPerefer;
        // Starting time for calculating every datas to search in algorithm
        double start = System.currentTimeMillis();
        for (int j = 1; j <= testList.getLength(); j += 3) {
            DirectedGraph stopGraph = toFillGraph(stopDatas);// ResetVertices in stopGraph
            testOrigin = testList.getEntry(j);
            testDestination = testList.getEntry(j + 1);
            testPerefer = testList.getEntry(j + 2);
            if (testPerefer.equals("1")) {
                testFlag = true;
                DirectedGraph.minimumTimeAlgorithm(stopGraph, testOrigin, testDestination);// minimum Time Algorithm
            } else if (testPerefer.equals("0")) {
                testFlag = true;
                // fewer stop algorithm
                stopGraph.fewerStopsAlgorithm(stopGraph.containsVertexByValue(testOrigin),
                        stopGraph.containsVertexByValue(testDestination));
            }

        }
        // Ending time
        double end = System.currentTimeMillis();

        double total = (end - start) / 1000;// calculate total time
        double average = total / 100;// calculate average time per each data
        String ANSI_RED = "\u001B[31m";// red color
        String ANSI_RESET = "\u001B[0m";// reset color
        String color = ANSI_RED + total + ANSI_RESET;// add color to string

        System.out.println("Average time: " + color + " seconds");
        System.out.println();
        testFlag = false;
        DirectedGraph stopGraph = toFillGraph(stopDatas);// ResetVertices in stopGraph
        // Take input from user for minimum time or fewer stops
        // Take input from user for minimum time or fewer stops
        Scanner inputScanner = new Scanner(System.in);
        System.out.println("Write origin station : ");
        String origin = inputScanner.nextLine();
        while (true) {
            if (!(stopGraph.contains(origin))) {
                System.out
                        .println("Origin station is not valid or given station not found. Please enter a valid entry.");// if
                                                                                                                        // user
                                                                                                                        // typed
                                                                                                                        // invalid
                                                                                                                        // entry
                origin = inputScanner.nextLine();

            } else {
                break;
            }
        }
        System.out.println("Write destination station : ");
        String destination = inputScanner.nextLine();
        while (true) {
            if (!(stopGraph.contains(destination))) {
                System.out.println(
                        "Destination station is not valid or given station not found. Please enter a valid entry.");// if
                                                                                                                    // user
                                                                                                                    // typed
                                                                                                                    // invalid
                                                                                                                    // entry
                destination = inputScanner.nextLine();

            } else {
                break;
            }
        }
        System.out
                .println("Write preferation '0' if you want to go fewer stops, '1' if you want to go minimum time : ");
        String preferation = inputScanner.next();
        while (true) {
            if (!Objects.equals(preferation, "0") && !Objects.equals(preferation, "1")) {
                System.out.println("Entry is not valid, Please enter a '1' or '0' entry.");// if user typed invalid
                                                                                           // entry
                preferation = inputScanner.next();
            } else if (!preferation.equals("1") && !preferation.equals("0")) {
                System.out.println("Entry is not valid, Please enter a '1' or '0' entry.");// if user typed invalid
                                                                                           // entry
                preferation = inputScanner.next();

            } else {
                break;
            }
        }
        System.out.println();
        // writing outputs according to preferation
        if (((preferation.equals("1")) && (origin.equals(stopGraph.containsVertexByValue(origin).getStopName()))
                && (destination.equals(stopGraph.containsVertexByValue(destination).getStopName())))) {
            String ANSI_YELLOW = "\u001B[33m";
            String ANSI_GREEN = "\u001B[32m";
            String colorText = ANSI_YELLOW + origin + ANSI_RESET;
            String colorText2 = ANSI_GREEN + destination + ANSI_RESET;
            System.out.println("Origin: " + colorText);
            System.out.println("Destination : " + colorText2);
            System.out.println("Preferation: Minimum Time");
            System.out.println();
            DirectedGraph.minimumTimeAlgorithm(stopGraph, origin, destination);
        } else if (((preferation.equals("0")) && (origin.equals(stopGraph.containsVertexByValue(origin).getStopName()))
                && destination.equals(stopGraph.containsVertexByValue(destination).getStopName()))) {
            String ANSI_YELLOW = "\u001B[33m";
            String ANSI_GREEN = "\u001B[32m";
            String colorText = ANSI_YELLOW + origin + ANSI_RESET;
            String colorText2 = ANSI_GREEN + destination + ANSI_RESET;
            System.out.println("Origin: " + colorText);
            System.out.println("Destination : " + colorText2);
            System.out.println("Preferation: Fewer Stops");
            System.out.println();
            stopGraph.fewerStopsAlgorithm(stopGraph.containsVertexByValue(origin),
                    stopGraph.containsVertexByValue(destination));

        }

    }

    public static DirectedGraph toFillGraph(ListInterface<String> stopDatas) {
        // adding stops and its values
        DirectedGraph stopGraph = new DirectedGraph<>();
        int i = 1;

        try {
            while (i <= stopDatas.getLength()) {
                try {
                    if (stopDatas.getEntry(i + 5).equals(stopDatas.getEntry(i + 13))) {
                        while (stopDatas.getEntry(i + 5).equals(stopDatas.getEntry(i + 13))) {// while stops are on the
                                                                                              // same line
                            // stopID stopName arrivalTime stopSequence directionID routeShortName
                            // routeLongName routeType
                            Vertex v1 = new Vertex(Integer.parseInt(stopDatas.getEntry(i)), stopDatas.getEntry(i + 1),
                                    Integer.parseInt(stopDatas.getEntry(i + 2)),
                                    Integer.parseInt(stopDatas.getEntry(i + 3)),
                                    Integer.parseInt(stopDatas.getEntry(i + 4)), stopDatas.getEntry(i + 5),
                                    stopDatas.getEntry(i + 6), Integer.parseInt(stopDatas.getEntry(i + 7)));
                            Vertex v2 = new Vertex(Integer.parseInt(stopDatas.getEntry(i + 8)),
                                    stopDatas.getEntry(i + 9), Integer.parseInt(stopDatas.getEntry(i + 10)),
                                    Integer.parseInt(stopDatas.getEntry(i + 11)),
                                    Integer.parseInt(stopDatas.getEntry(i + 12)), stopDatas.getEntry(i + 13),
                                    stopDatas.getEntry(i + 14), Integer.parseInt(stopDatas.getEntry(i + 15)));
                            stopGraph.addVertex(v1, v2);
                            i += 8;
                        }
                    } else {
                        i += 8;

                    }
                } catch (Exception IndexOutOfBoundsException) {
                    Vertex v1 = new Vertex(Integer.parseInt(stopDatas.getEntry(i - 8)), stopDatas.getEntry(i - 7),
                            Integer.parseInt(stopDatas.getEntry(i - 6)), Integer.parseInt(stopDatas.getEntry(i - 5)),
                            Integer.parseInt(stopDatas.getEntry(i - 4)), stopDatas.getEntry(i - 3),
                            stopDatas.getEntry(i - 2), Integer.parseInt(stopDatas.getEntry(i - 1)));
                    Vertex v2 = new Vertex(Integer.parseInt(stopDatas.getEntry(i)), stopDatas.getEntry(i + 1),
                            Integer.parseInt(stopDatas.getEntry(i + 2)), Integer.parseInt(stopDatas.getEntry(i + 3)),
                            Integer.parseInt(stopDatas.getEntry(i + 4)), stopDatas.getEntry(i + 5),
                            stopDatas.getEntry(i + 6), Integer.parseInt(stopDatas.getEntry(i + 7)));
                    stopGraph.addVertex(v1, v2);
                    i += 8;
                }

            }
        } catch (Exception IndexOutOfBoundsException) {
            System.out.println("Index out of bounds exception");
        }
        return stopGraph;

    }

}
