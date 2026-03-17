import java.util.Random;

public abstract class Actor extends Thread {

    protected final String actorName;
    protected final SharedBuffer buffer;
    protected final EventLogger logger;
    protected final AnimationEventBus eventBus;
    protected final Random random;

    protected int lastPosition;
    protected int maxOperationsPerTurn;
    protected int minSleepMillis;
    protected int maxSleepMillis;

    public Actor(
            String actorName,
            SharedBuffer buffer,
            EventLogger logger,
            AnimationEventBus eventBus,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        if (actorName == null || actorName.isBlank()) {
            throw new IllegalArgumentException("actorName no puede estar vacío");
        }
        if (buffer == null) {
            throw new IllegalArgumentException("buffer no puede ser null");
        }
        if (logger == null) {
            throw new IllegalArgumentException("logger no puede ser null");
        }
        if (maxOperationsPerTurn <= 0) {
            throw new IllegalArgumentException("maxOperationsPerTurn debe ser mayor que 0");
        }
        if (minSleepMillis < 0 || maxSleepMillis < 0) {
            throw new IllegalArgumentException("Los tiempos de espera no pueden ser negativos");
        }
        if (minSleepMillis > maxSleepMillis) {
            throw new IllegalArgumentException("minSleepMillis no puede ser mayor que maxSleepMillis");
        }

        this.actorName = actorName;
        this.buffer = buffer;
        this.logger = logger;
        this.eventBus = eventBus;
        this.random = new Random();

        this.lastPosition = 0;
        this.maxOperationsPerTurn = maxOperationsPerTurn;
        this.minSleepMillis = minSleepMillis;
        this.maxSleepMillis = maxSleepMillis;

        setName(actorName);
    }

    public String getActorName() {
        return actorName;
    }

    public int getLastPosition() {
        return lastPosition;
    }

    public void setLastPosition(int lastPosition) {
        this.lastPosition = normalizePosition(lastPosition);
    }

    public int getMaxOperationsPerTurn() {
        return maxOperationsPerTurn;
    }

    public void setMaxOperationsPerTurn(int maxOperationsPerTurn) {
        if (maxOperationsPerTurn <= 0) {
            throw new IllegalArgumentException("maxOperationsPerTurn debe ser mayor que 0");
        }
        this.maxOperationsPerTurn = maxOperationsPerTurn;
    }

    protected int nextPosition(int currentPosition) {
        return (currentPosition + 1) % buffer.getCapacity();
    }

    protected int getStartScanPosition() {
        return nextPosition(lastPosition);
    }

    protected int drawOperationsTarget() {
        return random.nextInt(maxOperationsPerTurn) + 1;
    }

    protected void sleepRandomTime() {
        int sleepTime = minSleepMillis;

        if (maxSleepMillis > minSleepMillis) {
            sleepTime += random.nextInt(maxSleepMillis - minSleepMillis + 1);
        }

        try {
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log(actorName, "Interrumpido durante sleep");
        }
    }

    protected int normalizePosition(int position) {
        int capacity = buffer.getCapacity();
        int normalized = position % capacity;
        return normalized < 0 ? normalized + capacity : normalized;
    }

    protected void log(String message) {
        logger.log(actorName, message);
    }

    protected void logBufferSnapshot(String prefix) {
        logger.log(actorName, prefix + " " + buffer.bufferSnapshot());
    }

    protected void publishEvent(
            EventType eventType,
            Integer position,
            Integer value,
            ActorState actorState,
            int operationsTarget,
            int operationsDone,
            String message,
            ConsumerType consumerType
    ) {
        AnimationEvent event = new AnimationEvent(
                eventType,
                actorName,
                consumerType,
                position,
                value,
                actorState,
                operationsTarget,
                operationsDone,
                message,
                buffer.createSnapshot()
        );

        eventBus.publish(event);
    }

    protected abstract boolean isFinished();

    protected abstract void executeTurn();

    @Override
    public void run() {
        while (!isFinished()) {
            executeTurn();

            if (!isFinished()) {
                sleepRandomTime();
            }
        }

        log("Terminó su ejecución.");
    }
}