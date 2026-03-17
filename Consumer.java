public abstract class Consumer extends Actor {

    protected final ConsumerType consumerType;
    protected int accumulatedSum;

    public Consumer(
            String actorName,
            ConsumerType consumerType,
            SharedBuffer buffer,
            EventLogger logger,
            AnimationEventBus eventBus,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                actorName,
                buffer,
                logger,
                eventBus,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );

        if (consumerType == null) {
            throw new IllegalArgumentException("consumerType no puede ser null");
        }

        this.consumerType = consumerType;
        this.accumulatedSum = 0;
        this.buffer.setConsumerSum(consumerType, 0);
        this.buffer.setConsumerLastPosition(consumerType, 0);
    }

    public ConsumerType getConsumerType() {
        return consumerType;
    }

    public int getAccumulatedSum() {
        return accumulatedSum;
    }

    protected void addToSum(int value) {
        accumulatedSum += value;
        buffer.setConsumerSum(consumerType, accumulatedSum);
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

        publishEvent(
                EventType.TURN_STARTED,
                null,
                null,
                buffer.getConsumerState(consumerType),
                operationsTarget,
                operationsDone,
                actorName + " inicia turno",
                consumerType
        );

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

                lastPosition = currentIndex;
                buffer.setConsumerLastPosition(consumerType, lastPosition);

                publishEvent(
                        EventType.SCAN_POSITION,
                        currentIndex,
                        slot.isOccupied() ? slot.getValue() : null,
                        buffer.getConsumerState(consumerType),
                        operationsTarget,
                        operationsDone,
                        actorName + " escanea posición " + currentIndex,
                        consumerType
                );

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

                            publishEvent(
                                    EventType.CONSUMED,
                                    currentIndex,
                                    consumedValue,
                                    buffer.getConsumerState(consumerType),
                                    operationsTarget,
                                    operationsDone,
                                    actorName + " consumió " + consumedValue + " en posición " + currentIndex,
                                    consumerType
                            );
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

                    publishEvent(
                            EventType.STATE_CHANGED,
                            null,
                            null,
                            ActorState.FINISHED,
                            operationsTarget,
                            operationsDone,
                            actorName + " cambia a FINISHED",
                            consumerType
                    );
                } else {
                    buffer.setConsumerState(consumerType, ActorState.PAUSED);
                    log("No encontró valores válidos. Cambia a PAUSED.");

                    publishEvent(
                            EventType.STATE_CHANGED,
                            null,
                            null,
                            ActorState.PAUSED,
                            operationsTarget,
                            operationsDone,
                            actorName + " cambia a PAUSED",
                            consumerType
                    );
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

        publishEvent(
                EventType.TURN_FINISHED,
                null,
                null,
                buffer.getConsumerState(consumerType),
                operationsTarget,
                operationsDone,
                actorName + " finaliza turno",
                consumerType
        );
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

                        publishEvent(
                                EventType.STATE_CHANGED,
                                null,
                                null,
                                ActorState.ACTIVE,
                                0,
                                0,
                                actorName + " se reactiva y vuelve a ACTIVE",
                                consumerType
                        );
                    } else if (buffer.isProducerFinished()) {
                        buffer.setConsumerState(consumerType, ActorState.FINISHED);
                        log("Despierta, revisa, no hay valores válidos y el productor terminó. Cambia a FINISHED.");

                        publishEvent(
                                EventType.STATE_CHANGED,
                                null,
                                null,
                                ActorState.FINISHED,
                                0,
                                0,
                                actorName + " cambia a FINISHED",
                                consumerType
                        );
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