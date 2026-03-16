import java.util.List;

public class Producer extends Actor {

    private final List<Integer> inputNumbers;
    private int inputIndex;

    public Producer(
            SharedBuffer buffer,
            EventLogger logger,
            List<Integer> inputNumbers,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                "Producer",
                buffer,
                logger,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );

        if (inputNumbers == null) {
            throw new IllegalArgumentException("inputNumbers no puede ser null");
        }

        this.inputNumbers = inputNumbers;
        this.inputIndex = 0;
    }

    @Override
    protected boolean isFinished() {
        return buffer.getProducerState() == ActorState.FINISHED;
    }

    @Override
    protected void executeTurn() {
        if (buffer.getProducerState() == ActorState.PAUSED) {
            waitIfPaused();
            return;
        }

        if (buffer.getProducerState() == ActorState.FINISHED) {
            return;
        }

        int operationsTarget = drawOperationsTarget();
        int operationsDone = 0;
        boolean acquired = false;

        try {
            buffer.getMutex().acquire();
            acquired = true;

            if (buffer.getProducerState() == ActorState.FINISHED) {
                return;
            }

            int startIndex = getStartScanPosition();
            int currentIndex = startIndex;
            boolean completedLoop = false;

            while (!completedLoop && operationsDone < operationsTarget) {

                if (!hasMoreInput()) {
                    finishProducer();
                    break;
                }

                if (!buffer.getSlot(currentIndex).isOccupied()) {
                    int value = inputNumbers.get(inputIndex);
                    boolean inserted = buffer.insertAt(currentIndex, value);

                    if (inserted) {
                        inputIndex++;
                        operationsDone++;

                        log("Insertó " + value + " en la posición " + currentIndex);
                        logBufferSnapshot("Buffer después de insertar:");
                    }
                }

                lastPosition = currentIndex;
                currentIndex = nextPosition(currentIndex);

                if (currentIndex == startIndex) {
                    completedLoop = true;
                }
            }

            if (buffer.getProducerState() != ActorState.FINISHED) {
                if (operationsDone == 0 && buffer.isFull()) {
                    buffer.setProducerState(ActorState.PAUSED);
                    log("Cambia a PAUSED porque el buffer está lleno.");
                } else if (buffer.getProducerState() != ActorState.PAUSED) {
                    buffer.setProducerState(ActorState.ACTIVE);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log("Interrumpido durante la ejecución.");
        } finally {
            if (acquired) {
                buffer.getMutex().release();
            }
        }

        if (operationsDone > 0) {
            buffer.wakeAllConsumers();
        }
    }

    private void waitIfPaused() {
        try {
            log("Está en PAUSED. Esperando liberación de espacio...");
            buffer.getProducerWakeSemaphore().acquire();

            boolean acquired = false;
            try {
                buffer.getMutex().acquire();
                acquired = true;

                if (buffer.getProducerState() != ActorState.FINISHED) {
                    buffer.setProducerState(ActorState.ACTIVE);
                    log("Se reactiva y vuelve a ACTIVE.");
                }
            } finally {
                if (acquired) {
                    buffer.getMutex().release();
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log("Interrumpido mientras esperaba reactivación.");
        }
    }

    private boolean hasMoreInput() {
        return inputIndex < inputNumbers.size();
    }

    private void finishProducer() {
        buffer.setProducerFinished(true);
        buffer.setProducerState(ActorState.FINISHED);
        log("Terminó de leer todos los números del archivo. Cambia a FINISHED.");
        buffer.wakeAllConsumers();
    }
}