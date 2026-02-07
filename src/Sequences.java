
public class Sequences<S,I> {
    private S line;
    private I stopSequence;

    public Sequences(S line, I stopSequence) {
        this.setLine(line);
        this.setStopSequence(stopSequence);
    }
    public S getLine() {
        return line;
    }
    public void setLine(S line) {
        this.line = line;
    }
    public I getStopSequence() {
        return stopSequence;
    }
    public void setStopSequence(I stopSequence) {
        this.stopSequence = stopSequence;
    }
}
