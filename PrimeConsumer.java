public class PrimeConsumer extends Consumer {

    public PrimeConsumer(
            SharedBuffer buffer,
            EventLogger logger,
            AnimationEventBus eventBus,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                "Consumer-PRIME",
                ConsumerType.PRIME,
                buffer,
                logger,
                eventBus,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );
    }
}