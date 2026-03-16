public class PrimeConsumer extends Consumer {

    public PrimeConsumer(
            SharedBuffer buffer,
            EventLogger logger,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                "Consumer-PRIME",
                ConsumerType.PRIME,
                buffer,
                logger,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );
    }
}