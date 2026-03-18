public class Config {
    private final int bufferSize;
    private final int producerMaxPerTurn;
    private final int evenConsumerMaxPerTurn;
    private final int oddConsumerMaxPerTurn;
    private final int primeConsumerMaxPerTurn;
    private final String inputFilePath;
    private final int minSleepMillis;
    private final int maxSleepMillis;

    public Config(int bufferSize, int producerMaxPerTurn, int evenConsumerMaxPerTurn, int oddConsumerMaxPerTurn, int primeConsumerMaxPerTurn, String inputFilePath, int minSleepMillis, int maxSleepMillis) 
    {
        if (bufferSize <= 0) { throw new IllegalArgumentException("bufferSize debe ser mayor que 0"); }

        if (producerMaxPerTurn <= 0) { throw new IllegalArgumentException("producerMaxPerTurn debe ser mayor que 0"); }

        if (evenConsumerMaxPerTurn <= 0) { throw new IllegalArgumentException("evenConsumerMaxPerTurn debe ser mayor que 0");}

        if (oddConsumerMaxPerTurn <= 0) { throw new IllegalArgumentException("oddConsumerMaxPerTurn debe ser mayor que 0");}

        if (primeConsumerMaxPerTurn <= 0) { throw new IllegalArgumentException("primeConsumerMaxPerTurn debe ser mayor que 0");}

        if (inputFilePath == null || inputFilePath.isBlank()) { throw new IllegalArgumentException("inputFilePath no puede estar vacío");}

        if (minSleepMillis < 0 || maxSleepMillis < 0) { throw new IllegalArgumentException("Los tiempos de espera no pueden ser negativos");}

        if (minSleepMillis > maxSleepMillis) { throw new IllegalArgumentException("minSleepMillis no puede ser mayor que maxSleepMillis");}

        this.bufferSize = bufferSize;
        this.producerMaxPerTurn = producerMaxPerTurn;
        this.evenConsumerMaxPerTurn = evenConsumerMaxPerTurn;
        this.oddConsumerMaxPerTurn = oddConsumerMaxPerTurn;
        this.primeConsumerMaxPerTurn = primeConsumerMaxPerTurn;
        this.inputFilePath = inputFilePath;
        this.minSleepMillis = minSleepMillis;
        this.maxSleepMillis = maxSleepMillis;
    }

    public int getBufferSize() {
        return bufferSize;
    }

    public int getProducerMaxPerTurn() {
        return producerMaxPerTurn;
    }

    public int getEvenConsumerMaxPerTurn() {
        return evenConsumerMaxPerTurn;
    }

    public int getOddConsumerMaxPerTurn() {
        return oddConsumerMaxPerTurn;
    }

    public int getPrimeConsumerMaxPerTurn() {
        return primeConsumerMaxPerTurn;
    }

    public String getInputFilePath() {
        return inputFilePath;
    }

    public int getMinSleepMillis() {
        return minSleepMillis;
    }

    public int getMaxSleepMillis() {
        return maxSleepMillis;
    }

    public static Config defaultConfig() {
        return new Config(
                100,              
                100,               
                100,           
                100,            
                100,          
                "Archivo_3.txt",     
                150,            
                400             
        );
    }

    @Override
    public String toString() {
        return "Config{" +
                "bufferSize=" + bufferSize +
                ", producerMaxPerTurn=" + producerMaxPerTurn +
                ", evenConsumerMaxPerTurn=" + evenConsumerMaxPerTurn +
                ", oddConsumerMaxPerTurn=" + oddConsumerMaxPerTurn +
                ", primeConsumerMaxPerTurn=" + primeConsumerMaxPerTurn +
                ", inputFilePath='" + inputFilePath + '\'' +
                ", minSleepMillis=" + minSleepMillis +
                ", maxSleepMillis=" + maxSleepMillis +
                '}';
    }
}