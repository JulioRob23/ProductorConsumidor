import java.io.IOException;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Config config = Config.defaultConfig();
        EventLogger logger = new EventLogger();

        logger.log("Iniciando sistema Productor-Consumidor...");
        logger.log("Configuración: " + config);

        try {
            List<Integer> inputNumbers = InputReader.readNumbers(config.getInputFilePath());

            logger.log("Se cargaron " + inputNumbers.size() + " números desde el archivo.");
            logger.log("Números de entrada: " + inputNumbers);

            SharedBuffer buffer = new SharedBuffer(config.getBufferSize());
            AnimationEventBus eventBus = new AnimationEventBus();
            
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

            logger.log("Iniciando hilos...");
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

            logger.log("Todos los hilos han terminado.");
            logger.log("=== RESULTADOS FINALES ===");
            logger.log("Suma pares = " + evenConsumer.getAccumulatedSum());
            logger.log("Suma impares = " + oddConsumer.getAccumulatedSum());
            logger.log("Suma primos = " + primeConsumer.getAccumulatedSum());
            logger.log("Estado final del buffer: " + buffer.bufferSnapshot());
            logger.log("Ocupación final del buffer: " + buffer.getOccupiedCount() + "/" + buffer.getCapacity());

        } catch (IOException e) {
            logger.log("Error al leer el archivo de entrada: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.log("La ejecución principal fue interrumpida.");
        } catch (Exception e) {
            logger.log("Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}