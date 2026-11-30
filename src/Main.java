import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

@SuppressWarnings("ALL")
public class Main {
    static boolean testFlag;

    public static void main(String[] args) {
        String csvPath = (args.length > 0 && !args[0].trim().isEmpty())
                ? args[0].trim()
                : "Paris_RER_Metro_v2.csv";
        File csvFile = new File(csvPath);
        if (!csvFile.exists() || !csvFile.isFile() || !csvFile.canRead()) {
            System.out.println("Error: Dataset file not found or not readable: " + csvPath);
            return;
        }
        System.out.println("Using dataset: " + csvPath);
        boolean isParisDataset = csvFile.getName().equals("Paris_RER_Metro_v2.csv");

        // Creating Alist for storing datas
        ListInterface<String> stopDatas = new AList<>();
        try {
            Scanner scanner = new Scanner(csvFile, "UTF-8");// Reading file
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
            return;
        }

        DirectedGraph stopGraph = toFillGraph(stopDatas);

        final String ANSI_RESET = "\u001B[0m";
        if (isParisDataset) {
            // Creating AList for storing datas from test.csv
            ListInterface<String> testList = new AList<>();
            try {
                Scanner scanner = new Scanner(new File("Test100.csv"), "UTF-8");// Reading file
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
            int totalQueryCount = 0;
            int validQueryCount = 0;
            int invalidQueryCount = 0;
            // Starting time for calculating every datas to search in algorithm
            double start = System.currentTimeMillis();
            for (int j = 1; j <= testList.getLength(); j += 3) {
                totalQueryCount++;
                testOrigin = testList.getEntry(j);
                testDestination = testList.getEntry(j + 1);
                testPerefer = testList.getEntry(j + 2);
                if (!stopGraph.contains(testOrigin) || !stopGraph.contains(testDestination)
                        || (!testPerefer.equals("1") && !testPerefer.equals("0"))) {
                    invalidQueryCount++;
                    continue;
                }
                validQueryCount++;
                if (testPerefer.equals("1")) {
                    testFlag = true;
                    DirectedGraph.minimumTimeAlgorithm(stopGraph, testOrigin, testDestination);// minimum Time Algorithm
                } else {
                    testFlag = true;
                    // fewer stop algorithm
                    stopGraph.fewerStopsAlgorithm(stopGraph.containsVertexByValue(testOrigin),
                            stopGraph.containsVertexByValue(testDestination));
                }

            }
            // Ending time
            double end = System.currentTimeMillis();

            double total = (end - start) / 1000.0;// calculate total time
            double average = validQueryCount > 0 ? total / validQueryCount : 0.0;// calculate average time per valid query
            String ANSI_RED = "\u001B[31m";// red color
            String color = ANSI_RED + average + ANSI_RESET;// add color to string

            System.out.println("Total queries: " + totalQueryCount);
            System.out.println("Valid queries: " + validQueryCount);
            System.out.println("Invalid queries: " + invalidQueryCount);
            System.out.println("Total time: " + total + " seconds");
            System.out.println("Average time: " + color + " seconds");
            System.out.println();
        }
        testFlag = false;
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
        if (preferation.equals("1")) {
            String ANSI_YELLOW = "\u001B[33m";
            String ANSI_GREEN = "\u001B[32m";
            String colorText = ANSI_YELLOW + origin + ANSI_RESET;
            String colorText2 = ANSI_GREEN + destination + ANSI_RESET;
            System.out.println("Origin: " + colorText);
            System.out.println("Destination : " + colorText2);
            System.out.println("Preferation: Minimum Time");
            System.out.println();
            List<DirectedGraph.PathResult> routes = DirectedGraph.findKShortestPaths(stopGraph, origin, destination, 5);
            if (routes.isEmpty()) {
                System.out.println("There is no connection between " + origin + " and " + destination + ".");
            } else {
                for (int rIdx = 0; rIdx < routes.size(); rIdx++) {
                    printAlternativeRoute(rIdx + 1, routes.get(rIdx));
                }
            }
        } else if (preferation.equals("0")) {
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

        while (i + 15 <= stopDatas.getLength()) {
            boolean sameRoute = stopDatas.getEntry(i + 5).equals(stopDatas.getEntry(i + 13));
            boolean sameDirection = stopDatas.getEntry(i + 4).equals(stopDatas.getEntry(i + 12));
            int seq1 = Integer.parseInt(stopDatas.getEntry(i + 3));
            int seq2 = Integer.parseInt(stopDatas.getEntry(i + 11));

            if (sameRoute && sameDirection && seq2 == seq1 + 1) {
                // stopID stopName arrivalTime stopSequence directionID routeShortName
                // routeLongName routeType
                Vertex v1 = new Vertex(Integer.parseInt(stopDatas.getEntry(i)), stopDatas.getEntry(i + 1),
                        Integer.parseInt(stopDatas.getEntry(i + 2)),
                        seq1,
                        Integer.parseInt(stopDatas.getEntry(i + 4)), stopDatas.getEntry(i + 5),
                        stopDatas.getEntry(i + 6), Integer.parseInt(stopDatas.getEntry(i + 7)));
                Vertex v2 = new Vertex(Integer.parseInt(stopDatas.getEntry(i + 8)),
                        stopDatas.getEntry(i + 9), Integer.parseInt(stopDatas.getEntry(i + 10)),
                        seq2,
                        Integer.parseInt(stopDatas.getEntry(i + 12)), stopDatas.getEntry(i + 13),
                        stopDatas.getEntry(i + 14), Integer.parseInt(stopDatas.getEntry(i + 15)));
                stopGraph.addVertex(v1, v2);
            }
            i += 8;
        }
        stopGraph.addTransferEdges();
        return stopGraph;

    }

    private static void printAlternativeRoute(int routeNumber, DirectedGraph.PathResult route) {
        System.out.println("===== ALTERNATIVE ROUTE " + routeNumber + " =====");
        List<Vertex> vertices = route.getVertices();
        List<Edge> edges = route.getEdges();

        if (edges.isEmpty() && !vertices.isEmpty()) {
            String stop = (String) vertices.get(0).getStopName();
            System.out.println("Route: " + stop);
            System.out.println("Metro stops: 0");
            System.out.println("Transfers: 0");
            System.out.println("Total duration: 0 minutes");
            System.out.println();
            return;
        }

        StringBuilder routeSummary = new StringBuilder();
        for (int i = 0; i < vertices.size(); i++) {
            String name = (String) vertices.get(i).getStopName();
            if (i == 0 || !name.equals(vertices.get(i - 1).getStopName())) {
                if (routeSummary.length() > 0) {
                    routeSummary.append(" -> ");
                }
                routeSummary.append(name);
            }
        }
        System.out.println("Route: " + routeSummary);

        int metroStops = 0;
        int transfers = 0;
        String currentLine = null;
        String segmentStart = null;

        for (Edge edge : edges) {
            if (edge.getType() == Edge.EdgeType.TRANSFER) {
                if (currentLine != null && segmentStart != null) {
                    System.out.println("Line " + currentLine + ": " + segmentStart + " -> " + edge.getSource().getStopName());
                }
                String nextLine = (String) edge.getDestination().getRouteShortName();
                System.out.println("Transfer at " + edge.getSource().getStopName() + " -> Line " + nextLine);
                transfers++;
                currentLine = nextLine;
                segmentStart = (String) edge.getDestination().getStopName();
            } else {
                if (currentLine == null) {
                    currentLine = (String) edge.getSource().getRouteShortName();
                    segmentStart = (String) edge.getSource().getStopName();
                }
                metroStops++;
            }
        }

        if (currentLine != null && segmentStart != null && !vertices.isEmpty()) {
            System.out.println("Line " + currentLine + ": " + segmentStart + " -> " + vertices.get(vertices.size() - 1).getStopName());
        }

        System.out.println("Metro stops: " + metroStops);
        System.out.println("Transfers: " + transfers);
        System.out.println("Total duration: " + (route.getTotalCost() / 60) + " minutes");
        System.out.println();
    }

}
