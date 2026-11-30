import java.util.*;

@SuppressWarnings("ALL")
public class DirectedGraph<S, I> {
    private static final int TRANSFER_TIME_SECONDS = 180;
    private final HashMap<Integer, Vertex> vertices;
    private final HashMap<String, List<Vertex>> verticesByStopName;
	private boolean tempFlag;
    public DirectedGraph() {
        this.vertices = new HashMap<>();
        this.verticesByStopName = new HashMap<>();
    }

    private Vertex getOrCreateVertex(Vertex v) {
        Integer stopId = (Integer) v.getStopIDs().getEntry(1);
        Vertex existing = vertices.get(stopId);
        if (existing != null) {
            existing.stopSequenceAddition(v.getRouteShortName(), v.getStopSequence());
            return existing;
        }
        vertices.put(stopId, v);
        String stopName = (String) v.getStopName();
        verticesByStopName.computeIfAbsent(stopName, k -> new ArrayList<>()).add(v);
        return v;
    }

    public void addTransferEdges() {
        for (List<Vertex> group : verticesByStopName.values()) {
            if (group.size() < 2) {
                continue;
            }
            for (int i = 0; i < group.size(); i++) {
                Vertex a = group.get(i);
                for (int j = i + 1; j < group.size(); j++) {
                    Vertex b = group.get(j);
                    if (!hasTransferEdge(a, b)) {
                        a.addEdge(new Edge(a, b, TRANSFER_TIME_SECONDS, Edge.EdgeType.TRANSFER));
                    }
                    if (!hasTransferEdge(b, a)) {
                        b.addEdge(new Edge(b, a, TRANSFER_TIME_SECONDS, Edge.EdgeType.TRANSFER));
                    }
                }
            }
        }
    }

    private boolean hasTransferEdge(Vertex source, Vertex destination) {
        for (int i = 1; i <= source.getEdges().getLength(); i++) {
            Edge edge = (Edge) source.getEdges().getEntry(i);
            if (edge.getType() == Edge.EdgeType.TRANSFER && edge.getDestination().equals(destination)) {
                return true;
            }
        }
        return false;
    }

    public void addVertex(Vertex v1, Vertex v2) {
        Vertex u = getOrCreateVertex(v1);
        Vertex w = getOrCreateVertex(v2);
        int weight = Math.abs((Integer) v1.getArrivalTime() - (Integer) v2.getArrivalTime());
        Edge edge = new Edge(u, w, weight);
        u.addEdge(edge);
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
        return verticesByStopName.containsKey(stopName);
    }

    public Vertex containsVertexByValue(String value) {
        List<Vertex> list = verticesByStopName.get(value);
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    public boolean contains(String value) {
        return verticesByStopName.containsKey(value);
    }

    public Vertex getVertexById(int stopID) {
        return vertices.get(stopID);
    }

    public List<Vertex> getVerticesByStopName(String stopName) {
        List<Vertex> list = verticesByStopName.get(stopName);
        return list != null ? Collections.unmodifiableList(list) : Collections.emptyList();
    }

    public Vertex getVertexByValue(String stopName) {
        return containsVertexByValue(stopName);
    }

    public static class PathResult implements Comparable<PathResult> {
        private final List<Vertex> vertices;
        private final List<Edge> edges;
        private final int totalCost;

        public PathResult(List<Vertex> vertices, List<Edge> edges, int totalCost) {
            this.vertices = Collections.unmodifiableList(new ArrayList<>(vertices));
            this.edges = Collections.unmodifiableList(new ArrayList<>(edges));
            this.totalCost = totalCost;
        }

        public List<Vertex> getVertices() {
            return vertices;
        }

        public List<Edge> getEdges() {
            return edges;
        }

        public int getTotalCost() {
            return totalCost;
        }

        public String getSignature() {
            StringBuilder sb = new StringBuilder();
            if (!vertices.isEmpty()) {
                sb.append(vertices.get(0).getStopIDs().getEntry(1));
            }
            for (int i = 0; i < edges.size(); i++) {
                Edge e = edges.get(i);
                sb.append("-[").append(e.getType()).append("]->")
                  .append(e.getDestination().getStopIDs().getEntry(1));
            }
            return sb.toString();
        }

        @Override
        public int compareTo(PathResult other) {
            return Integer.compare(this.totalCost, other.totalCost);
        }
    }

    private static class SearchState {
        final Vertex vertex;
        final boolean lastWasTransfer;

        SearchState(Vertex vertex, boolean lastWasTransfer) {
            this.vertex = vertex;
            this.lastWasTransfer = lastWasTransfer;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SearchState)) return false;
            SearchState that = (SearchState) o;
            return lastWasTransfer == that.lastWasTransfer && Objects.equals(vertex, that.vertex);
        }

        @Override
        public int hashCode() {
            return Objects.hash(vertex, lastWasTransfer);
        }
    }

    private static class StateNode implements Comparable<StateNode> {
        final SearchState state;
        final int distance;

        StateNode(SearchState state, int distance) {
            this.state = state;
            this.distance = distance;
        }

        @Override
        public int compareTo(StateNode other) {
            return Integer.compare(this.distance, other.distance);
        }
    }

    private static PathResult dijkstraSinglePath(List<Vertex> startVertices, Set<Vertex> endSet,
            Set<Vertex> bannedVertices, Set<String> bannedStopNames, Set<Edge> bannedEdges, boolean initialLastWasTransfer) {
        Map<SearchState, Integer> distances = new HashMap<>();
        Map<SearchState, SearchState> parents = new HashMap<>();
        Map<SearchState, Edge> parentEdges = new HashMap<>();
        PriorityQueue<StateNode> pq = new PriorityQueue<>();

        for (Vertex s : startVertices) {
            if (bannedVertices.contains(s)) {
                continue;
            }
            SearchState initState = new SearchState(s, initialLastWasTransfer);
            distances.put(initState, 0);
            pq.add(new StateNode(initState, 0));
        }

        SearchState reachedEnd = null;
        while (!pq.isEmpty()) {
            StateNode current = pq.poll();
            SearchState currentState = current.state;

            if (current.distance > distances.getOrDefault(currentState, Integer.MAX_VALUE)) {
                continue;
            }
            if (endSet.contains(currentState.vertex)) {
                reachedEnd = currentState;
                break;
            }

            for (int i = 1; i <= currentState.vertex.getEdges().getLength(); i++) {
                Edge edge = (Edge) currentState.vertex.getEdges().getEntry(i);
                if (bannedEdges.contains(edge)) {
                    continue;
                }
                boolean isTransfer = edge.getType() == Edge.EdgeType.TRANSFER;
                if (currentState.lastWasTransfer && isTransfer) {
                    continue;
                }
                Vertex neighbor = edge.getDestination();
                if (bannedVertices.contains(neighbor)) {
                    continue;
                }
                if (!isTransfer && bannedStopNames.contains((String) neighbor.getStopName())) {
                    continue;
                }

                SearchState nextState = new SearchState(neighbor, isTransfer);
                int newDistance = current.distance + edge.getWeight();
                if (newDistance < distances.getOrDefault(nextState, Integer.MAX_VALUE)) {
                    distances.put(nextState, newDistance);
                    parents.put(nextState, currentState);
                    parentEdges.put(nextState, edge);
                    pq.add(new StateNode(nextState, newDistance));
                }
            }
        }

        if (reachedEnd == null) {
            return null;
        }

        List<Vertex> pathVertices = new ArrayList<>();
        List<Edge> pathEdges = new ArrayList<>();
        SearchState curr = reachedEnd;
        while (curr != null) {
            pathVertices.add(curr.vertex);
            Edge e = parentEdges.get(curr);
            if (e != null) {
                pathEdges.add(e);
            }
            curr = parents.get(curr);
        }
        Collections.reverse(pathVertices);
        Collections.reverse(pathEdges);
        return new PathResult(pathVertices, pathEdges, distances.get(reachedEnd));
    }

    private static List<PathResult> findKShortestPathsFromSingleStart(Vertex start, Set<Vertex> endSet, int k) {
        List<PathResult> accepted = new ArrayList<>();
        PathResult firstPath = dijkstraSinglePath(Collections.singletonList(start), endSet,
                Collections.emptySet(), Collections.singleton((String) start.getStopName()), Collections.emptySet(), true);
        if (firstPath == null) {
            return accepted;
        }

        accepted.add(firstPath);
        Set<String> seenSignatures = new HashSet<>();
        seenSignatures.add(firstPath.getSignature());
        PriorityQueue<PathResult> candidates = new PriorityQueue<>();

        for (int idx = 1; idx < k; idx++) {
            PathResult prevPath = accepted.get(idx - 1);
            List<Vertex> prevVertices = prevPath.getVertices();
            List<Edge> prevEdges = prevPath.getEdges();

            for (int spurIndex = 0; spurIndex < prevEdges.size(); spurIndex++) {
                Vertex spurNode = prevVertices.get(spurIndex);
                List<Vertex> rootVertices = prevVertices.subList(0, spurIndex + 1);
                List<Edge> rootEdges = prevEdges.subList(0, spurIndex);

                Set<Vertex> bannedVertices = new HashSet<>(rootVertices);
                bannedVertices.remove(spurNode);

                Set<String> bannedStopNames = new HashSet<>();
                for (Vertex rv : rootVertices) {
                    bannedStopNames.add((String) rv.getStopName());
                }
                bannedStopNames.remove((String) spurNode.getStopName());

                Set<Edge> bannedEdges = new HashSet<>();
                for (PathResult p : accepted) {
                    if (p.getEdges().size() > spurIndex && p.getEdges().subList(0, spurIndex).equals(rootEdges)) {
                        bannedEdges.add(p.getEdges().get(spurIndex));
                    }
                }

                boolean rootEndsWithTransfer = spurIndex == 0
                        || rootEdges.get(spurIndex - 1).getType() == Edge.EdgeType.TRANSFER;
                PathResult spurPath = dijkstraSinglePath(Collections.singletonList(spurNode), endSet,
                        bannedVertices, bannedStopNames, bannedEdges, rootEndsWithTransfer);

                if (spurPath != null) {
                    List<Vertex> totalVertices = new ArrayList<>(rootVertices);
                    List<Vertex> spurVerts = spurPath.getVertices();
                    for (int j = 1; j < spurVerts.size(); j++) {
                        totalVertices.add(spurVerts.get(j));
                    }
                    List<Edge> totalEdges = new ArrayList<>(rootEdges);
                    totalEdges.addAll(spurPath.getEdges());
                    int rootCost = 0;
                    for (Edge e : rootEdges) {
                        rootCost += e.getWeight();
                    }
                    PathResult candidate = new PathResult(totalVertices, totalEdges, rootCost + spurPath.getTotalCost());
                    if (!hasPhysicalStationLoop(candidate) && seenSignatures.add(candidate.getSignature())) {
                        candidates.add(candidate);
                    }
                }
            }

            if (candidates.isEmpty()) {
                break;
            }
            accepted.add(candidates.poll());
        }

        return accepted;
    }

    private static boolean hasPhysicalStationLoop(PathResult path) {
        Set<String> visitedStops = new HashSet<>();
        List<Vertex> verts = path.getVertices();
        List<Edge> edges = path.getEdges();
        if (verts.isEmpty()) {
            return false;
        }
        visitedStops.add((String) verts.get(0).getStopName());
        for (Edge edge : edges) {
            if (edge.getType() == Edge.EdgeType.METRO) {
                String destName = (String) edge.getDestination().getStopName();
                if (!visitedStops.add(destName)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<PathResult> findKShortestPaths(DirectedGraph graph, String startVertex, String endVertex, int k) {
        List<PathResult> result = new ArrayList<>();
        if (k <= 0) {
            return result;
        }

        List<Vertex> startVertices = graph.getVerticesByStopName(startVertex);
        List<Vertex> endVertices = graph.getVerticesByStopName(endVertex);
        if (startVertices.isEmpty() || endVertices.isEmpty()) {
            return result;
        }

        if (startVertex.equals(endVertex)) {
            result.add(new PathResult(Collections.singletonList(startVertices.get(0)), Collections.emptyList(), 0));
            return result;
        }

        Set<Vertex> endSet = new HashSet<>(endVertices);
        Map<String, PathResult> mergedBySignature = new HashMap<>();
        for (Vertex start : startVertices) {
            for (PathResult path : findKShortestPathsFromSingleStart(start, endSet, k)) {
                mergedBySignature.putIfAbsent(path.getSignature(), path);
            }
        }

        List<PathResult> sorted = new ArrayList<>(mergedBySignature.values());
        Collections.sort(sorted);
        return sorted.size() > k ? new ArrayList<>(sorted.subList(0, k)) : sorted;
    }

    private static class DijkstraNode implements Comparable<DijkstraNode> {
        final Vertex vertex;
        final int distance;

        DijkstraNode(Vertex vertex, int distance) {
            this.vertex = vertex;
            this.distance = distance;
        }

        @Override
        public int compareTo(DijkstraNode other) {
            return Integer.compare(this.distance, other.distance);
        }
    }

    public static void minimumTimeAlgorithm(DirectedGraph graph, String startVertex, String endVertex) {
        List<Vertex> startVertices = graph.getVerticesByStopName(startVertex);
        List<Vertex> endVertices = graph.getVerticesByStopName(endVertex);

        if (startVertices.isEmpty()) {
            System.out.println("Start vertex not found in the graph.");
            return;
        }
        if (endVertices.isEmpty()) {
            System.out.println("End vertex not found in the graph.");
            return;
        }

        if (startVertex.equals(endVertex)) {
            if (!Main.testFlag) {
                System.out.println("Shortest path from " + startVertex + " to " + endVertex + ":");
                System.out.println(startVertex + " (0 Stations)");
                System.out.println("Total Arrival Time: 0 minutes");
            }
            return;
        }

        Set<Vertex> endSet = new HashSet<>(endVertices);
        Map<Vertex, Integer> distances = new HashMap<>();
        Map<Vertex, Vertex> parents = new HashMap<>();
        Map<Vertex, Edge> parentEdges = new HashMap<>();

        for (Object obj : graph.vertices()) {
            distances.put((Vertex) obj, Integer.MAX_VALUE);
        }

        PriorityQueue<DijkstraNode> priorityQueue = new PriorityQueue<>();
        for (Vertex s : startVertices) {
            distances.put(s, 0);
            priorityQueue.add(new DijkstraNode(s, 0));
        }

        Vertex reachedEnd = null;
        while (!priorityQueue.isEmpty()) {
            DijkstraNode current = priorityQueue.poll();
            Vertex currentVertex = current.vertex;

            if (current.distance > distances.getOrDefault(currentVertex, Integer.MAX_VALUE)) {
                continue;
            }
            if (endSet.contains(currentVertex)) {
                reachedEnd = currentVertex;
                break;
            }

            for (int i = 1; i <= currentVertex.getEdges().getLength(); i++) {
                Edge edge = (Edge) currentVertex.getEdges().getEntry(i);
                Vertex neighbor = edge.getDestination();

                int newDistance = current.distance + edge.getWeight();
                if (newDistance < distances.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    distances.put(neighbor, newDistance);
                    parents.put(neighbor, currentVertex);
                    parentEdges.put(neighbor, edge);
                    priorityQueue.add(new DijkstraNode(neighbor, newDistance));
                }
            }
        }

        if (!Main.testFlag) {
            printShortestPath(startVertex, endVertex, reachedEnd, distances, parents, parentEdges);
        }
    }

    private static void printShortestPath(String startVertex, String endVertex, Vertex reachedEnd,
            Map<Vertex, Integer> distances, Map<Vertex, Vertex> parents, Map<Vertex, Edge> parentEdges) {
        if (reachedEnd == null || distances.getOrDefault(reachedEnd, Integer.MAX_VALUE) == Integer.MAX_VALUE) {
            System.out.println("There is no connection between " + startVertex + " and " + endVertex + ".");
            return;
        }

        int totalDistance = distances.get(reachedEnd);
        List<Edge> routeEdges = new ArrayList<>();
        Vertex current = reachedEnd;
        while (parents.containsKey(current)) {
            Edge edge = parentEdges.get(current);
            routeEdges.add(edge);
            current = parents.get(current);
        }
        Collections.reverse(routeEdges);

        System.out.println("Shortest path from " + startVertex + " to " + endVertex + ":");
        String currentLine = null;
        String segmentStartStop = null;
        int segmentStops = 0;

        for (Edge edge : routeEdges) {
            if (edge.getType() == Edge.EdgeType.TRANSFER) {
                if (segmentStops > 0) {
                    System.out.println("Line: " + currentLine);
                    System.out.println(segmentStartStop + " -> " + edge.getSource().getStopName() + " (" + segmentStops + " Stations)");
                    segmentStops = 0;
                }
                String nextLine = (String) edge.getDestination().getRouteShortName();
                System.out.println("Transfer at " + edge.getSource().getStopName() + " -> Line: " + nextLine);
                currentLine = nextLine;
                segmentStartStop = (String) edge.getDestination().getStopName();
            } else {
                if (currentLine == null) {
                    currentLine = (String) edge.getSource().getRouteShortName();
                    segmentStartStop = (String) edge.getSource().getStopName();
                }
                segmentStops++;
            }
        }

        if (segmentStops > 0) {
            System.out.println("Line: " + currentLine);
            System.out.println(segmentStartStop + " -> " + reachedEnd.getStopName() + " (" + segmentStops + " Stations)");
        }

        System.out.println("Total Arrival Time: " + (totalDistance / 60) + " minutes");
    }


    public List<Vertex> fewerStopsAlgorithm(Vertex start, Vertex goal) {
        if (start == null || goal == null) {
            if (!Main.testFlag) {
                System.out.println("Start or destination vertex not found in the graph.");
            }
            return null;
        }

        String startName = (String) start.getStopName();
        String goalName = (String) goal.getStopName();

        if (startName.equals(goalName)) {
            if (!Main.testFlag) {
                System.out.println("Fewer Stops:");
                System.out.println(startName + " (0 Stations)");
                System.out.println("Total Metro Stops: 0");
            }
            return Collections.singletonList(start);
        }

        List<Vertex> startVertices = getVerticesByStopName(startName);
        Set<Vertex> goalSet = new HashSet<>(getVerticesByStopName(goalName));
        if (startVertices.isEmpty() || goalSet.isEmpty()) {
            if (!Main.testFlag) {
                System.out.println("Start or destination vertex not found in the graph.");
            }
            return null;
        }

        Deque<Vertex> deque = new ArrayDeque<>();
        Map<Vertex, Integer> dist = new HashMap<>();
        Map<Vertex, Vertex> parentMap = new HashMap<>();
        Map<Vertex, Edge> parentEdgeMap = new HashMap<>();

        for (Vertex s : startVertices) {
            dist.put(s, 0);
            deque.addFirst(s);
        }

        Vertex reachedGoal = null;
        while (!deque.isEmpty()) {
            Vertex current = deque.pollFirst();
            if (goalSet.contains(current)) {
                reachedGoal = current;
                break;
            }

            int currentDist = dist.get(current);
            for (int i = 1; i <= current.getEdges().getLength(); i++) {
                Edge edge = (Edge) current.getEdges().getEntry(i);
                Vertex neighbor = edge.getDestination();
                int weight = (edge.getType() == Edge.EdgeType.TRANSFER) ? 0 : 1;
                int newDist = currentDist + weight;

                if (newDist < dist.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    dist.put(neighbor, newDist);
                    parentMap.put(neighbor, current);
                    parentEdgeMap.put(neighbor, edge);
                    if (weight == 0) {
                        deque.addFirst(neighbor);
                    } else {
                        deque.addLast(neighbor);
                    }
                }
            }
        }

        if (reachedGoal == null) {
            if (!Main.testFlag) {
                System.out.println("There is no connection!");
            }
            return null;
        }

        List<Vertex> path = new ArrayList<>();
        List<Edge> routeEdges = new ArrayList<>();
        Vertex curr = reachedGoal;
        while (curr != null) {
            path.add(curr);
            Edge edge = parentEdgeMap.get(curr);
            if (edge != null) {
                routeEdges.add(edge);
            }
            curr = parentMap.get(curr);
        }
        Collections.reverse(path);
        Collections.reverse(routeEdges);

        if (!Main.testFlag) {
            System.out.println("Fewer Stops:");
            String currentLine = null;
            String segmentStartStop = null;
            int segmentStops = 0;

            for (Edge edge : routeEdges) {
                if (edge.getType() == Edge.EdgeType.TRANSFER) {
                    if (segmentStops > 0) {
                        System.out.println("Line: " + currentLine);
                        System.out.println(segmentStartStop + " -> " + edge.getSource().getStopName() + " (" + segmentStops + " Stations)");
                        segmentStops = 0;
                    }
                    String nextLine = (String) edge.getDestination().getRouteShortName();
                    System.out.println("Transfer at " + edge.getSource().getStopName() + " -> Line: " + nextLine);
                    currentLine = nextLine;
                    segmentStartStop = (String) edge.getDestination().getStopName();
                } else {
                    if (currentLine == null) {
                        currentLine = (String) edge.getSource().getRouteShortName();
                        segmentStartStop = (String) edge.getSource().getStopName();
                    }
                    segmentStops++;
                }
            }

            if (segmentStops > 0) {
                System.out.println("Line: " + currentLine);
                System.out.println(segmentStartStop + " -> " + reachedGoal.getStopName() + " (" + segmentStops + " Stations)");
            }

            System.out.println("Total Metro Stops: " + dist.get(reachedGoal));
        }

        return path;
    }


    public Queue<String> getBreadthFirstTraversal(String origin) {
        resetVertices();
        Queue<String> traversalOrder = new LinkedList<>(); // Queue of vertex labels
        Queue<Vertex> vertexQueue = new LinkedList<>(); // Queue of Vertex objects

        Vertex originVertex = containsVertexByValue(origin);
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

        Vertex originVertex = containsVertexByValue(origin);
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

