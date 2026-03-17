public class AnimationEvent {

    private final EventType eventType;
    private final String actorName;
    private final ConsumerType consumerType;
    private final Integer position;
    private final Integer value;
    private final ActorState actorState;
    private final int operationsTarget;
    private final int operationsDone;
    private final String message;
    private final AnimationSnapshot snapshot;

    public AnimationEvent(
            EventType eventType,
            String actorName,
            ConsumerType consumerType,
            Integer position,
            Integer value,
            ActorState actorState,
            int operationsTarget,
            int operationsDone,
            String message,
            AnimationSnapshot snapshot
    ) {
        this.eventType = eventType;
        this.actorName = actorName;
        this.consumerType = consumerType;
        this.position = position;
        this.value = value;
        this.actorState = actorState;
        this.operationsTarget = operationsTarget;
        this.operationsDone = operationsDone;
        this.message = message;
        this.snapshot = snapshot;
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getActorName() {
        return actorName;
    }

    public ConsumerType getConsumerType() {
        return consumerType;
    }

    public Integer getPosition() {
        return position;
    }

    public Integer getValue() {
        return value;
    }

    public ActorState getActorState() {
        return actorState;
    }

    public int getOperationsTarget() {
        return operationsTarget;
    }

    public int getOperationsDone() {
        return operationsDone;
    }

    public String getMessage() {
        return message;
    }

    public AnimationSnapshot getSnapshot() {
        return snapshot;
    }

    

    @Override
    public String toString() {
        return "AnimationEvent{" +
                "eventType=" + eventType +
                ", actorName='" + actorName + '\'' +
                ", consumerType=" + consumerType +
                ", position=" + position +
                ", value=" + value +
                ", actorState=" + actorState +
                ", operationsTarget=" + operationsTarget +
                ", operationsDone=" + operationsDone +
                ", message='" + message + '\'' +
                ", snapshot=" + snapshot +
                '}';
    }
}