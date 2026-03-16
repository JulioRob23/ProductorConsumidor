import java.util.concurrent.Semaphore;

public class SharedBuffer {

    private final Slot[] slots;
    private final int capacity;
    private int occupiedCount;

    private boolean producerFinished;

    private final Semaphore mutex;
    private final Semaphore producerWake;
    private final Semaphore evenWake;
    private final Semaphore oddWake;
    private final Semaphore primeWake;

    private ActorState producerState;
    private ActorState evenState;
    private ActorState oddState;
    private ActorState primeState;

    public SharedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("La capacidad del buffer debe ser mayor que 0");
        }

        this.capacity = capacity;
        this.slots = new Slot[capacity];
        for (int i = 0; i < capacity; i++) {
            this.slots[i] = new Slot();
        }

        this.occupiedCount = 0;
        this.producerFinished = false;

        this.mutex = new Semaphore(1);
        this.producerWake = new Semaphore(0);
        this.evenWake = new Semaphore(0);
        this.oddWake = new Semaphore(0);
        this.primeWake = new Semaphore(0);

        this.producerState = ActorState.ACTIVE;
        this.evenState = ActorState.ACTIVE;
        this.oddState = ActorState.ACTIVE;
        this.primeState = ActorState.ACTIVE;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupiedCount() {
        return occupiedCount;
    }

    public boolean isProducerFinished() {
        return producerFinished;
    }

    public void setProducerFinished(boolean producerFinished) {
        this.producerFinished = producerFinished;
    }

    public Semaphore getMutex() {
        return mutex;
    }

    public Semaphore getProducerWakeSemaphore() {
        return producerWake;
    }

    public Semaphore getConsumerWakeSemaphore(ConsumerType type) {
        switch (type) {
            case EVEN: return evenWake;
            case ODD: return oddWake;
            case PRIME: return primeWake;
            default: throw new IllegalArgumentException("Tipo de consumidor desconocido: " + type);
        }
    }

    public ActorState getProducerState() {
        return producerState;
    }

    public void setProducerState(ActorState producerState) {
        this.producerState = producerState;
    }

    public ActorState getConsumerState(ConsumerType type) {
        switch (type) {
            case EVEN: return evenState;
            case ODD: return oddState;
            case PRIME: return primeState;
            default: throw new IllegalArgumentException("Tipo de consumidor desconocido: " + type);
        }
    }

    public void setConsumerState(ConsumerType type, ActorState state) {
        switch (type) {
            case EVEN: evenState = state; break;
            case ODD: oddState = state; break;
            case PRIME: primeState = state; break;
            default: throw new IllegalArgumentException("Tipo de consumidor desconocido: " + type);
        }
    }

    public Slot getSlot(int index) {
        validateIndex(index);
        return slots[index];
    }

    public boolean isFull() {
        return occupiedCount == capacity;
    }

    public boolean isEmpty() {
        return occupiedCount == 0;
    }

    public boolean insertAt(int index, int value) {
        validateIndex(index);

        Slot slot = slots[index];
        if (slot.isOccupied()) {
            return false;
        }

        slot.setValue(value);
        slot.setOccupied(true);
        occupiedCount++;
        return true;
    }

    public Integer consumeAt(int index) {
        validateIndex(index);

        Slot slot = slots[index];
        if (!slot.isOccupied()) {
            return null;
        }

        Integer value = slot.getValue();
        slot.clear();
        occupiedCount--;
        return value;
    }

    public boolean hasConsumableValue(ConsumerType type) {
        for (Slot slot : slots) {
            if (slot.isOccupied()) {
                Integer value = slot.getValue();
                if (value != null && NumberClassifier.classify(value) == type) {
                    return true;
                }
            }
        }
        return false;
    }

    public void wakeProducer() {
        if (producerWake.availablePermits() == 0) {
            producerWake.release();
        }
    }

    public void wakeConsumer(ConsumerType type) {
        Semaphore semaphore = getConsumerWakeSemaphore(type);
        if (semaphore.availablePermits() == 0) {
            semaphore.release();
        }
    }

    public void wakeAllConsumers() {
        wakeConsumer(ConsumerType.EVEN);
        wakeConsumer(ConsumerType.ODD);
        wakeConsumer(ConsumerType.PRIME);
    }

    public boolean allConsumersFinished() {
        return producerState == ActorState.FINISHED
                && evenState == ActorState.FINISHED
                && oddState == ActorState.FINISHED
                && primeState == ActorState.FINISHED;
    }

    public String bufferSnapshot() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < slots.length; i++) {
            sb.append(slots[i].toString());
            if (i < slots.length - 1) {
                sb.append(" ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= capacity) {
            throw new IndexOutOfBoundsException(
                    "Índice fuera de rango: " + index + ", capacidad: " + capacity
            );
        }
    }
}