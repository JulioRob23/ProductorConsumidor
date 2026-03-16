public abstract class Consumer extends Actor {

    protected final ConsumerType consumerType;
    protected int accumulatedSum;

    public Consumer(
            String actorName,
            ConsumerType consumerType,
            SharedBuffer buffer,
            EventLogger logger,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                actorName,
                buffer,
                logger,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );

        if (consumerType == null) {
            throw new IllegalArgumentException("consumerType no puede ser null");
        }

        this.consumerType = consumerType;
        this.accumulatedSum = 0;
    }

    public ConsumerType getConsumerType() {
        return consumerType;
    }

    public int getAccumulatedSum() {
        return accumulatedSum;
    }

    protected void addToSum(int value) {
        accumulatedSum += value;
    }

    @Override
    protected boolean isFinished() {
        return buffer.getConsumerState(consumerType) == ActorState.FINISHED;
    }

    @Override
    protected void executeTurn() {
        if (buffer.getConsumerState(consumerType) == ActorState.PAUSED) {
            waitIfPaused();
            return;
        }

        if (buffer.getConsumerState(consumerType) == ActorState.FINISHED) {
            return;
        }

        int operationsTarget = drawOperationsTarget();
        int operationsDone = 0;
        boolean foundAny = false;
        boolean acquired = false;

        try {
            buffer.getMutex().acquire();
            acquired = true;

            if (buffer.getConsumerState(consumerType) == ActorState.FINISHED) {
                return;
            }

            int startIndex = getStartScanPosition();
            int currentIndex = startIndex;
            boolean completedLoop = false;

            while (!completedLoop && operationsDone < operationsTarget) {
                Slot slot = buffer.getSlot(currentIndex);

                if (slot.isOccupied()) {
                    Integer value = slot.getValue();

                    if (value != null && matches(value)) {
                        Integer consumedValue = buffer.consumeAt(currentIndex);

                        if (consumedValue != null) {
                            addToSum(consumedValue);
                            operationsDone++;
                            foundAny = true;

                            log("Consumió " + consumedValue + " de la posición " + currentIndex);
                            log("Suma acumulada = " + accumulatedSum);
                            logBufferSnapshot("Buffer después de consumir:");
                        }
                    }
                }

                lastPosition = currentIndex;
                currentIndex = nextPosition(currentIndex);

                if (currentIndex == startIndex) {
                    completedLoop = true;
                }
            }

            if (!foundAny) {
                if (buffer.isProducerFinished()) {
                    buffer.setConsumerState(consumerType, ActorState.FINISHED);
                    log("No encontró valores válidos y el productor ya terminó. Cambia a FINISHED.");
                } else {
                    buffer.setConsumerState(consumerType, ActorState.PAUSED);
                    log("No encontró valores válidos. Cambia a PAUSED.");
                }
            } else {
                buffer.setConsumerState(consumerType, ActorState.ACTIVE);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log("Interrumpido durante la ejecución.");
        } finally {
            if (acquired) {
                buffer.getMutex().release();
            }
        }

        if (foundAny) {
            buffer.wakeProducer();
        }
    }

    private void waitIfPaused() {
        try {
            log("Está en PAUSED. Esperando nuevos valores...");

            buffer.getConsumerWakeSemaphore(consumerType).acquire();

            boolean acquired = false;
            try {
                buffer.getMutex().acquire();
                acquired = true;

                if (buffer.getConsumerState(consumerType) != ActorState.FINISHED) {
                    if (buffer.hasConsumableValue(consumerType)) {
                        buffer.setConsumerState(consumerType, ActorState.ACTIVE);
                        log("Se reactiva y vuelve a ACTIVE.");
                    } else if (buffer.isProducerFinished()) {
                        buffer.setConsumerState(consumerType, ActorState.FINISHED);
                        log("Despierta, revisa, no hay valores válidos y el productor terminó. Cambia a FINISHED.");
                    }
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

    protected boolean matches(int value) {
        return NumberClassifier.classify(value) == consumerType;
    }
}