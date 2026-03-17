public class AnimationSnapshot {

    private final String bufferSnapshot;
    private final int occupiedCount;
    private final int bufferCapacity;

    private final ActorState producerState;
    private final ActorState evenState;
    private final ActorState oddState;
    private final ActorState primeState;

    private final int producerLastPosition;
    private final int evenLastPosition;
    private final int oddLastPosition;
    private final int primeLastPosition;

    private final int evenSum;
    private final int oddSum;
    private final int primeSum;

    public AnimationSnapshot(
            String bufferSnapshot,
            int occupiedCount,
            int bufferCapacity,
            ActorState producerState,
            ActorState evenState,
            ActorState oddState,
            ActorState primeState,
            int producerLastPosition,
            int evenLastPosition,
            int oddLastPosition,
            int primeLastPosition,
            int evenSum,
            int oddSum,
            int primeSum
    ) {
        this.bufferSnapshot = bufferSnapshot;
        this.occupiedCount = occupiedCount;
        this.bufferCapacity = bufferCapacity;
        this.producerState = producerState;
        this.evenState = evenState;
        this.oddState = oddState;
        this.primeState = primeState;
        this.producerLastPosition = producerLastPosition;
        this.evenLastPosition = evenLastPosition;
        this.oddLastPosition = oddLastPosition;
        this.primeLastPosition = primeLastPosition;
        this.evenSum = evenSum;
        this.oddSum = oddSum;
        this.primeSum = primeSum;
    }

    public String getBufferSnapshot() {
        return bufferSnapshot;
    }

    public int getOccupiedCount() {
        return occupiedCount;
    }

    public int getBufferCapacity() {
        return bufferCapacity;
    }

    public ActorState getProducerState() {
        return producerState;
    }

    public ActorState getEvenState() {
        return evenState;
    }

    public ActorState getOddState() {
        return oddState;
    }

    public ActorState getPrimeState() {
        return primeState;
    }

    public int getProducerLastPosition() {
        return producerLastPosition;
    }

    public int getEvenLastPosition() {
        return evenLastPosition;
    }

    public int getOddLastPosition() {
        return oddLastPosition;
    }

    public int getPrimeLastPosition() {
        return primeLastPosition;
    }

    public int getEvenSum() {
        return evenSum;
    }

    public int getOddSum() {
        return oddSum;
    }

    public int getPrimeSum() {
        return primeSum;
    }

    @Override
    public String toString() {
        return "AnimationSnapshot{" +
                "bufferSnapshot='" + bufferSnapshot + '\'' +
                ", occupiedCount=" + occupiedCount +
                ", bufferCapacity=" + bufferCapacity +
                ", producerState=" + producerState +
                ", evenState=" + evenState +
                ", oddState=" + oddState +
                ", primeState=" + primeState +
                ", producerLastPosition=" + producerLastPosition +
                ", evenLastPosition=" + evenLastPosition +
                ", oddLastPosition=" + oddLastPosition +
                ", primeLastPosition=" + primeLastPosition +
                ", evenSum=" + evenSum +
                ", oddSum=" + oddSum +
                ", primeSum=" + primeSum +
                '}';
    }
}