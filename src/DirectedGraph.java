import java.util.*;

@SuppressWarnings("ALL")
public class DirectedGraph<S, I> {
    private final HashMap<S, Vertex> vertices;
	private boolean tempFlag;
    public DirectedGraph() {
        this.vertices = new HashMap<>();
    }

    public void addVertex(Vertex v1, Vertex v2) {

        // if both vertexes are not in the graph already
        if ((!(vertices.containsKey(v1.getStopName())) && (!(vertices.containsKey(v2.getStopName()))))) {
            vertices.put((S) v1.getStopName(), v1);
            vertices.put((S) v2.getStopName(), v2);
            int weight;
            weight = Math.abs((Integer) v1.getArrivalTime() - (Integer) v2.getArrivalTime());
            Edge edge = new Edge(vertices.get(v1.getStopName()), vertices.get(v2.getStopName()), weight);
            vertices.get(v1.getStopName()).addEdge(edge);
        } else if ((!(vertices.containsKey(v1.getStopName())) && (vertices.containsKey(v2.getStopName())))) {// only vertex2 is in graph
            vertices.put((S) v1.getStopName(), v1);
            int weight = Math.abs((Integer) v1.getArrivalTime() - (Integer) v2.getArrivalTime());

            vertices.get(v2.getStopName()).stopSequenceAddition(v2.getRouteShortName(), v2.getStopSequence());

            Edge edge = new Edge(vertices.get(v1.getStopName()), vertices.get(v2.getStopName()), weight);
            vertices.get(v1.getStopName()).addEdge(edge);

        } else if ((vertices.containsKey(v1.getStopName()) && (!(vertices.containsKey(v2.getStopName()))))) {// only vertex1 is in graph
            vertices.put((S) v2.getStopName(), v2);
            int weight = Math.abs((Integer) v1.getArrivalTime() - (Integer) v2.getArrivalTime());

            vertices.get(v1.getStopName()).stopSequenceAddition(v1.getRouteShortName(), v1.getStopSequence());

            Edge edge = new Edge(vertices.get(v1.getStopName()), vertices.get(v2.getStopName()), weight);
            vertices.get(v1.getStopName()).addEdge(edge);
        } else {// both vertexes are in the graph
            int weight = Math.abs((Integer) v1.getArrivalTime() - (Integer) v2.getArrivalTime());

            vertices.get(v1.getStopName()).stopSequenceAddition(v1.getRouteShortName(), v1.getStopSequence());
            vertices.get(v2.getStopName()).stopSequenceAddition(v2.getRouteShortName(), v2.getStopSequence());

            Edge edge = new Edge(vertices.get(v1.getStopName()), vertices.get(v2.getStopName()), weight);
            vertices.get(v1.getStopName()).addEdge(edge);
        }

    }


    public void print() {

        for (Vertex v : vertices.values()) {
            System.out.print(v.getStopName() + " -> ");

            Iterator<Vertex> neighbors = v.getNeighborIterator();
            while (neighbors.hasNext()) {
                Vertex n = neighbors.next();
                System.out.print(n.getStopName() + " ");
            }
            System.out.println();
        }
    }

    public Iterable<Vertex> vertices() {
        return vertices.values();
    }

    public int size() {
        return vertices.size();
    }

    private void resetVertices() {
        for (Vertex v : vertices.values()) {
            v.unvisit();
            v.setArrivalTime(0);
            v.setParent(null);
        }
    }

    public void applyTransfers(Vertex vertex) {
        Iterator<Vertex> vrt = vertex.getNeighborIterator();
        ListInterface<String> stop_name = new AList<>();
        int i = 0;
        while (vrt.hasNext()) {
            if (vertex.getStopName().equals(vrt.next())) {
                stop_name.add((String) vertex.getStopName());

            }
        }

    }

    public boolean containsVertex(String stopName) {
        return vertices.containsKey(stopName);
    }

    public Vertex containsVertexByValue(String value) {
        for (Vertex vertex : vertices.values()) {
            if (vertex.getStopName().equals(value)) {
                return vertex;
            }
        }
        return null;
    }

    public boolean contains(String value) {
        for (Vertex vertex : vertices.values()) {
            if (vertex.getStopName().equals(value)) {
                return true;
            }
        }
        return false;
    }

    public Vertex getVertexById(int stopID) {
        return vertices.get(stopID);
    }

    public Vertex getVertexByValue(String stopName) {
        for (Vertex vertex : vertices.values()) {
            if (vertex.getStopName().equals(stopName)) {
                return vertex;
            }
        }
        return null; // Return null if the vertex with the specified stopName is not found
    }

    public static void minimumTimeAlgorithm(DirectedGraph graph, String startVertex, String endVertex) {
        // Create a priority queue based on arrival time to prioritize vertices with lower arrival times
        PriorityQueue<Vertex> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(v -> (int) v.getArrivalTime()));

        // Find the starting vertex in the graph
        Vertex start = graph.containsVertexByValue(startVertex);
        Vertex currentVertex;

        // Check if the start vertex is found in the graph
        if (start == null) {
            System.out.println("Start vertex not found in the graph.");
            return;
        }
        // Set the arrival time of the start vertex to 0
        start.setArrivalTime(0);

        // Add the start vertex to the priority queue
        priorityQueue.add(start);

        // Perform Dijkstra's algorithm
        while (!priorityQueue.isEmpty()) {
            // Retrieve the vertex with the minimum arrival time from the priority queue
            currentVertex = priorityQueue.poll();

            // Iterate through the edges of the current vertex
            for (int i = 1; i <= currentVertex.getEdges().getLength(); i++) {
                Edge edge = (Edge) currentVertex.getEdges().getEntry(i);
                Vertex neighbor = edge.getDestination();

                // Calculate the new distance from the start vertex to the neighbor through the current vertex
                int newDistance = (int) currentVertex.getArrivalTime() + edge.getWeight();

                // Update the arrival time and parent of the neighbor if a shorter path is found
                if (newDistance < (int) neighbor.getArrivalTime()) {
                    neighbor.setArrivalTime(newDistance);
                    neighbor.setParent(currentVertex);
                    priorityQueue.add(neighbor);
                }
            }
        }

        // Print the shortest path from start to end, if the test flag is not set
        if (!Main.testFlag) {
            printShortestPath(graph, startVertex, endVertex);
        }
    }

    public static void printShortestPath(DirectedGraph graph, String startVertex, String endVertex) {
        Vertex end = graph.containsVertexByValue(endVertex);
        if (end == null) {
            System.out.println("End vertex not found in the graph.");
            return;
        }
        Stack<String> path = new Stack<>();
        Stack<String> lines = new Stack<>();
        Vertex current = end;
        while (current != null) {
            path.push((String) current.getStopName());
            if (current.getParent() != null) {
                lines.push((String) current.getParent().getRouteShortName());
            }
            current = current.getParent();
        }
        System.out.println("Shortest path from " + startVertex + " to " + endVertex + ":");
        String prevLine = null;
        String startStop = null;
        String prevStop = null;
        int countStops = 0;
        while (!path.isEmpty()) {
            String stop = path.pop();
            countStops++;
            if (!lines.isEmpty()) {
                String line = lines.pop();

                if (prevLine == null || !prevLine.equals(line)) {
                    if (startStop != null) {
                        System.out.println(" -> " + stop + " (" + countStops + " Stations)");
                        countStops = 0;
                    } else {
                        if (stop.equals(startVertex)) {
                            System.out.print("Line: " + line + " \n" + stop);
                            startStop = stop;
                        } else {
                            System.out.print("Line: " + line + " \n" + stop + " (" + countStops + " Stations)");
                            startStop = stop;
                        }


                    }
                }
                prevStop = stop;
                if ((prevLine != null) && !prevLine.equals(line)) {
                    System.out.println("Line: " + line);
                    System.out.print(prevStop);

                }
                prevLine = line;


            } else {
                System.out.println(" -> " + stop + " (" + countStops + " Stations)");
            }
        }

        System.out.println("Total Arrival Time: " + (int) end.getArrivalTime() / 60 + " minutes");

    }


    public  List<Vertex> fewerStopsAlgorithm(Vertex start, Vertex goal) {
        Queue<Vertex> queue = new LinkedList<>();
        Map<Vertex, Vertex> parentMap = new HashMap<>();
        Set<Vertex> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Vertex current = queue.poll();

            if (current == goal) {
                List<Vertex> path = new ArrayList<>();
                while (current != null) {
                    path.add(current);
                    current = parentMap.get(current);
                }
                Collections.reverse(path);
                List<String> lines = new ArrayList<>();
                for (int i = 0; i < path.size(); i++) {
                    lines.add(String.valueOf(path.get(i).getRouteShortName()));
                }

                int temp = 0;
                String prevLine = null;
                String startStop = null;
                String prevStop = null;
				String line = null;
				int countStops = 0;

                if ((path != null && !path.isEmpty()) && (!Main.testFlag)) {
                    System.out.println("Fewer Stops:");
                    for (Vertex vertex : path) {
                        String stop = (String) vertex.getStopName();
                        countStops++;
                        if (!lines.isEmpty()) {
                             line = lines.get(temp);

                            if (prevLine == null || !prevLine.equals(line)) {
                                if (startStop != null) {
                                    System.out.println(" -> " + stop + " (" + countStops + " Stations) ");
                                    countStops = 0;
									if(stop.equals(goal.getStopName())){
										tempFlag=true;
									}
                                } else {
										System.out.print("Line: " + line + "\n" + stop);
										startStop = stop;

                                }
                            }

                            prevStop = stop;

                            if ((prevLine != null) && (!prevLine.equals(line) ) && (!prevStop.equals(goal.getStopName()))) {
                                System.out.println("Line: " + line);
                                System.out.print(prevStop);
                            }

                            prevLine = line;
                            temp++;
                        } else {

								System.out.println(" -> " + stop + " (" + countStops + " Stations) ");
								countStops = 0;


                        }
                    }

                    // Print the last stop outside the loop
					if((!prevStop.equals(goal.getStopName())) && (!prevLine.equals(line)) && (!tempFlag)  ){
							System.out.println(" -> " + prevStop + " (" + countStops + " Stations) ");
					}
					else {
						if((!tempFlag) &&((goal.stopSequenceList.getLength()>=3 )  ||  (prevLine.equals(line))) ){
							System.out.println(" -> " + prevStop + " (" + countStops + " Stations) ");
						}
					}
                } else {
                    if (!Main.testFlag) {
                        System.out.println("There is no connection!");
                    }

                }


                return path;
            }

            for (int i = 1; i <= current.getEdges().getLength(); i++) {
                Edge edge = (Edge) current.getEdges().getEntry(i);
                Vertex neighbor = edge.getDestination();
                if (!visited.contains(neighbor)) {
                    queue.add(neighbor);
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                }
            }
        }
        return null;
    }


    public Queue<String> getBreadthFirstTraversal(String origin) {
        resetVertices();
        Queue<String> traversalOrder = new LinkedList<>(); // Queue of vertex labels
        Queue<Vertex> vertexQueue = new LinkedList<>(); // Queue of Vertex objects

        Vertex originVertex = vertices.get(origin);
        originVertex.visit();

        traversalOrder.add(origin);    // Enqueue vertex label
        vertexQueue.add(originVertex); // Enqueue vertex

        while (!vertexQueue.isEmpty()) {
            Vertex frontVertex = vertexQueue.remove();
            Iterator<Vertex> neighbors = frontVertex.getNeighborIterator();

            while (neighbors.hasNext()) {
                Vertex nextNeighbor = neighbors.next();
                if (!nextNeighbor.isVisited()) {
                    nextNeighbor.visit();
                    traversalOrder.add((String) nextNeighbor.getStopName());
                    vertexQueue.add(nextNeighbor);
                } // end if
            } // end while
        } // end while

        return traversalOrder;
    } // end getBreadthFirstTraversal

    public Queue<String> getDepthFirstTraversal(String origin) {
        resetVertices();
        Queue<String> traversalOrder = new LinkedList<>();
        Stack<Vertex> vertexStack = new Stack<>();

        Vertex originVertex = vertices.get(origin);
        originVertex.visit();
        traversalOrder.add(origin);    // Enqueue the starting vertex label
        vertexStack.push(originVertex); // Push the starting vertex onto the stack

        while (!vertexStack.isEmpty()) {
            Vertex currentVertex = vertexStack.peek();
            Iterator<Vertex> neighbors = currentVertex.getNeighborIterator();
            boolean hasUnvisitedNeighbor = false;

            while (neighbors.hasNext()) {
                Vertex nextNeighbor = neighbors.next();
                if (!nextNeighbor.isVisited()) {
                    nextNeighbor.visit();
                    traversalOrder.add((String) nextNeighbor.getStopName()); // Enqueue the visited vertex label
                    vertexStack.push(nextNeighbor); // Push the visited vertex onto the stack
                    hasUnvisitedNeighbor = true;
                    break;
                }
            }

            if (!hasUnvisitedNeighbor) {
                // If the current vertex has no unvisited neighbors, pop it from the stack
                vertexStack.pop();
            }
        }

        return traversalOrder;
    }

}

