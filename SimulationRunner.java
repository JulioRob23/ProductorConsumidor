import java.io.IOException;
import java.util.List;

public class SimulationRunner implements Runnable {

    
    
    
    private final Config config;
    private final AnimationEventBus eventBus;
    private final EventLogger logger;

    public SimulationRunner(Config config, AnimationEventBus eventBus, EventLogger logger) {
        if (config == null) {
            throw new IllegalArgumentException("config no puede ser null");
        }
        if (eventBus == null) {
            throw new IllegalArgumentException("eventBus no puede ser null");
        }
        if (logger == null) {
            throw new IllegalArgumentException("logger no puede ser null");
        }

        this.config = config;
        this.eventBus = eventBus;
        this.logger = logger;
    }

    @Override
    public void run() {
        try {
            List<Integer> inputNumbers = InputReader.readNumbers(config.getInputFilePath());

            SharedBuffer buffer = new SharedBuffer(config.getBufferSize());

            eventBus.publish(new AnimationEvent(
                    EventType.SIMULATION_STARTED,
                    "SYSTEM",
                    null,
                    null,
                    null,
                    null,
                    0,
                    0,
                    "Simulación iniciada",
                    buffer.createSnapshot()
            ));

            Producer producer = new Producer(
                    buffer,
                    logger,
                    eventBus,
                    inputNumbers,
                    config.getProducerMaxPerTurn(),
                    config.getMinSleepMillis(),
                    config.getMaxSleepMillis()
            );

            EvenConsumer evenConsumer = new EvenConsumer(
                    buffer,
                    logger,
                    eventBus,
                    config.getEvenConsumerMaxPerTurn(),
                    config.getMinSleepMillis(),
                    config.getMaxSleepMillis()
            );

            OddConsumer oddConsumer = new OddConsumer(
                    buffer,
                    logger,
                    eventBus,
                    config.getOddConsumerMaxPerTurn(),
                    config.getMinSleepMillis(),
                    config.getMaxSleepMillis()
            );

            PrimeConsumer primeConsumer = new PrimeConsumer(
                    buffer,
                    logger,
                    eventBus,
                    config.getPrimeConsumerMaxPerTurn(),
                    config.getMinSleepMillis(),
                    config.getMaxSleepMillis()
            );

            producer.start();
            evenConsumer.start();
            oddConsumer.start();
            primeConsumer.start();

            producer.join();
            evenConsumer.join();
            oddConsumer.join();
            primeConsumer.join();

            eventBus.publish(new AnimationEvent(
                    EventType.SIMULATION_FINISHED,
                    "SYSTEM",
                    null,
                    null,
                    null,
                    null,
                    0,
                    0,
                    "Simulación finalizada",
                    buffer.createSnapshot()
            ));

        } catch (IOException e) {
            logger.log("SimulationRunner", "Error al leer el archivo: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log("SimulationRunner", "La simulación fue interrumpida.");
        } catch (Exception e) {
            logger.log("SimulationRunner", "Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}