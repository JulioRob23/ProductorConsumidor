import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class AnimationEventBus {

    private final BlockingQueue<AnimationEvent> queue;

    public AnimationEventBus() {
        this.queue = new LinkedBlockingQueue<>();
    }

    public void publish(AnimationEvent event) {
        if (event != null) {
            queue.offer(event);
        }
    }

    public AnimationEvent take() throws InterruptedException {
        return queue.take();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public BlockingQueue<AnimationEvent> getQueue() {
        return queue;
    }
}