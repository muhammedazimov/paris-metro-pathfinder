
public class Edge {
	public enum EdgeType {
		METRO,
		TRANSFER
	}

	private Vertex source;
	private Vertex destination;
	private int weight;
	private EdgeType type;

	public Edge(Vertex source, Vertex destination, int weight) {
		this(source, destination, weight, EdgeType.METRO);
	}

	public Edge(Vertex source, Vertex destination, int weight, EdgeType type) {
		this.source = source;
		this.destination = destination;
		this.weight = weight;
		this.type = type != null ? type : EdgeType.METRO;
	}

	public Vertex getSource() {
		return source;
	}

	public void setSource(Vertex source) {
		this.source = source;
	}

	public Vertex getDestination() {
		return destination;
	}

	public void setDestination(Vertex destination) {
		this.destination = destination;
	}

	public int getWeight() {
		return weight;
	}

	public void setWeight(int weight) {
		this.weight = weight;
	}

	public EdgeType getType() {
		return type;
	}

}
