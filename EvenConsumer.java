public class EvenConsumer extends Consumer {

    public EvenConsumer(
            SharedBuffer buffer,
            EventLogger logger,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                "Consumer-EVEN",
                ConsumerType.EVEN,
                buffer,
                logger,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );
    }
}