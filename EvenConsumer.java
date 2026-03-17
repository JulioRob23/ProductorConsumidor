public class EvenConsumer extends Consumer {

    public EvenConsumer(
            SharedBuffer buffer,
            EventLogger logger,
            AnimationEventBus eventBus,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                "Consumer-EVEN",
                ConsumerType.EVEN,
                buffer,
                logger,
                eventBus,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );
    }
}