public class OddConsumer extends Consumer {

    public OddConsumer(
            SharedBuffer buffer,
            EventLogger logger,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                "Consumer-ODD",
                ConsumerType.ODD,
                buffer,
                logger,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );
    }
}