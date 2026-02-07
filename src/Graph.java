import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
//This class implements graph data structure by using adjacency matrix representation
public class Graph<T> {
	private ArrayList<Vertex> vertices; // to keep vertex names
	private Edge[][] adjacency; // to keep edges
	private int size;


	public Graph(int size) {
		vertices = new ArrayList<Vertex>();
		adjacency = new Edge[size][size];
		this.size = size;
	}
	public void addVertex(Vertex v) {
		        vertices.add(v);
	}

	public void addEdge(Vertex vertex1, Vertex vertex2, int weight) {
		int index1 = vertices.indexOf(vertex1);
		int index2 = vertices.indexOf(vertex2);

		if (index1 != -1 && index2 != -1) {
			adjacency[index1][index2] = new Edge(vertex1,vertex2,weight);
		} else {
			System.out.println("Error: Invalid vertices");
		}
	}

	public int size() {
		return this.size;
	}

	public Edge[][] getAdjacency() {
		return adjacency;
	}

	public ArrayList<Vertex> getVertices() {
		return vertices;
	}

	public void print() {
		for (Vertex v : vertices) {
			System.out.print("\t(" + v + ")");
		}
		System.out.println();
		for (int i = 0; i < vertices.size(); i++) {
			System.out.print("(" + vertices.get(i) + ")\t");
			for (int j = 0; j < adjacency.length; j++) {
				System.out.print(adjacency[i][j] + "\t");
			}
			System.out.println();
		}
		System.out.println("Edges");
		int edge_count = 0;
		int total_weight = 0;
		for (int i = 0; i < vertices.size(); i++) {
			for (int j = 0; j < vertices.size(); j++) {
				if (adjacency[i][j].getWeight() > 0) {
					System.out.println(vertices.get(i) + "-" + vertices.get(j) + ":" + adjacency[i][j]);
					edge_count++;
					total_weight += adjacency[i][j].getWeight();
				}
			}
		}
		System.out.println("Total " + edge_count + " edges.");
		System.out.println("Total weight is " + total_weight);
		System.out.println();
	}

	public void BFS(String searched) {
		Queue<Integer> queue = new LinkedList<>();
		int root = vertices.indexOf(searched);

		queue.add(root);
		int[] visited = new int[size];
		visited[root] = 1;

		System.out.println("Breadthfirst search for " + searched + " vertex:");
		while (!queue.isEmpty()) {
			int current_vertex = queue.poll(); // the top element is selected and removed from queue
			System.out.print(vertices.get(current_vertex) + " ");

			int v;
			while ((v = unvisitedNeighbor(current_vertex, visited)) != -1) {
				queue.add(v);
				visited[v] = 1;
			}
		}
	}

	public int unvisitedNeighbor(int index, int[] visited) {
		for (int i = 0; i < adjacency.length; i++) {
			if (adjacency[index][i].getWeight() != 0 && visited[i] == 0)
				return i;
		}
		return -1;
	}

	public void DFS(String searched) {
		int root = vertices.indexOf(searched);
		boolean[] visited = new boolean[size];
		
		System.out.println("Depthfirst search for " + searched + " vertex:");

		solve_DFS(root, visited);
	}
	
	public void solve_DFS(int index, boolean []visited) {
		if (!visited[index]) {
			visited[index] = true; // Mark node as "visited"
			System.out.print(vertices.get(index) + " ");

			for (int j = 0; j < adjacency[index].length; j++) {
				if (adjacency[index][j].getWeight() != 0 && !visited[j]) {
					solve_DFS(j, visited); // Visit node
				}
			}
		}
	}

	public boolean addVertex(T vertexTable) {
		return false;
	}

	public boolean addEdge(T begin, T end, double edgeWeight) {
		return false;
	}

	public boolean hasEdge(T begin, T end) {
		return false;
	}

	public boolean isEmpty() {
		return false;
	}


	public int getNumberOfVertices() {
		return 0;
	}

	public int getNumberOfEdges() {
		return 0;
	}

	public void clear() {

	}

	public QueueInterface<T> getBreadthFirstTraversal(T origin) {
		return null;
	}

	public QueueInterface<T> getDepthFirstTraversal(T origin) {
		return null;
	}


	public StackInterface<T> getTopologicalOrder() {
		return null;
	}

	public int getShortestPath(T begin, T end, StackInterface<T> path) {
		return 0;
	}


	public boolean getCheapestPath(T begin, T end, StackInterface<T> path) {
		return false;
	}
}
