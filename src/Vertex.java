import java.util.*;

@SuppressWarnings("ALL")
public class Vertex<S extends Comparable<? super S>,I extends Comparable<? super I>> {
	private final AList<I> stopIDs = new AList<>();
	private S stopName;
	private I arrivalTime;
	private I stopSequence;
	private I directionID;
	private S routeShortName;
	private S routeLongName;
	private I routeType;
	private final AList<Edge> edges;
	private Vertex parent;
	private boolean visited;
	ArrayDictionary<S,I> arrivalTimeDict = new ArrayDictionary<>();
	AList<Sequences> stopSequenceList = new AList<>();


	public Vertex(I stopID, S stopName, I arrivalTime, I stopSequence, I directionID, S routeShortName,S routeLongName,I routeType ) {
		this.stopIDs.add(stopID);
		this.stopName = stopName;
		this.setArrivalTime(arrivalTime);
		this.setStopSequence(stopSequence);
		this.setDirectionID(directionID);
		this.setRouteShortName(routeShortName);
		this.setRouteLongName(routeLongName);
		this.setRouteType(routeType);
		this.arrivalTimeDict.add(routeShortName,arrivalTime);
		Sequences sq = new Sequences(routeShortName, stopSequence);
		this.stopSequenceList.add(sq);
		edges = new AList<Edge>();
		parent = null;
		visited = false;

	}
	public void stopSequenceAddition(S routeName, I stopSqnc) {
		Sequences sequence = new Sequences(routeName, stopSqnc);
		boolean sequenceExists = false;

		for (int i = 1; i <= this.stopSequenceList.getLength(); i++) {
			// Check if the given line and sequence already exist in stopSequenceList
			if (this.stopSequenceList.getEntry(i).getLine().equals(routeName) &&
					this.stopSequenceList.getEntry(i).getStopSequence() == stopSqnc) {
				sequenceExists = true;
				break;
			}
		}

		// If the sequence does not exist, add it to the list
		if (!sequenceExists) {
			this.stopSequenceList.add(sequence);
		}
	}

	public ArrayDictionary getArrivalTimeDict(){
		return  this.arrivalTimeDict;
	}

	public void addEdge(Edge e) {
		this.edges.add(e);
	}


	public AList<Edge> getEdges() {
		return this.edges;
	}


	public S getStopName() {
		return stopName;
	}

	public void setStopName(S stopName) {
		this.stopName = stopName;
	}

	public Vertex getParent() {
		return parent;
	}

	public void setParent(Vertex parent) {
		this.parent = parent;
	}



	public AList<Edge> getEdgeIterator() {
		return edges; // Replace with the actual method to get the iterator for the edges
	}

	public void visit() {
		this.visited = true;
	}

	public void unvisit() {
		this.visited = false;
	}

	public boolean isVisited() {
		return this.visited;
	}

	public Vertex getUnvisitedNeighbor() {
		Vertex result = null;

		Iterator<Vertex> neighbors = getNeighborIterator();
		while (neighbors.hasNext() && (result == null))
		{
			Vertex nextNeighbor = neighbors.next();
			if (!nextNeighbor.isVisited())
				result = nextNeighbor;
		} // end while

		return result;
	}

	public boolean hasEdge(S destinationID) {
		boolean found = false;
		Iterator<Vertex> neighbors = getNeighborIterator();
		while (neighbors.hasNext())
		{
			Vertex nextNeighbor = neighbors.next();
			if (nextNeighbor.getStopName().equals(destinationID))
			{
				found = true;
				break;
			}
		} // end while

		return found;
	}

	public Iterator<Vertex> getNeighborIterator()
	{
		return new NeighborIterator();
	} // end getNeighborIterator



	public I getArrivalTime() {
		return arrivalTime;
	}

	public void setArrivalTime(I arrivalTime) {
		this.arrivalTime = arrivalTime;
	}

	public AList<I> getStopIDs() {
		return stopIDs;
	}

	public void addStopID(I stopID) {
		this.stopIDs.add(stopID);
	}

	public I getStopSequence() {
		return stopSequence;
	}

	public void setStopSequence(I stopSequence) {
		this.stopSequence = stopSequence;
	}

	public I getDirectionID() {
		return directionID;
	}

	public void setDirectionID(I directionID) {
		this.directionID = directionID;
	}

	public S getRouteShortName() {
		return routeShortName;
	}

	public void setRouteShortName(S routeShortName) {
		this.routeShortName = routeShortName;
	}

	public S getRouteLongName() {
		return routeLongName;
	}

	public void setRouteLongName(S routeLongName) {
		this.routeLongName = routeLongName;
	}

	public I getRouteType() {
		return routeType;
	}

	public void setRouteType(I routeType) {
		this.routeType = routeType;
	}

	private class NeighborIterator implements Iterator<Vertex>
	{
		int edgeIndex = 0;
		private NeighborIterator()
		{
			edgeIndex = 0;
		} // end default constructor

		public boolean hasNext()
		{
			return edgeIndex < edges.getLength();
		} // end hasNext

		public Vertex next()
		{
			Vertex nextNeighbor = null;

			if (hasNext())
			{
				nextNeighbor = edges.getEntry(edgeIndex).getDestination();
				edgeIndex++;
			}
			else
				throw new NoSuchElementException();

			return nextNeighbor;
		} // end next

		public void remove()
		{
			throw new UnsupportedOperationException();
		} // end remove
	} // end NeighborIterator
}
