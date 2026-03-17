public class OddConsumer extends Consumer {

    public OddConsumer(
            SharedBuffer buffer,
            EventLogger logger,
            AnimationEventBus eventBus,
            int maxOperationsPerTurn,
            int minSleepMillis,
            int maxSleepMillis
    ) {
        super(
                "Consumer-ODD",
                ConsumerType.ODD,
                buffer,
                logger,
                eventBus,
                maxOperationsPerTurn,
                minSleepMillis,
                maxSleepMillis
        );
    }
}