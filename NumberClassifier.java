public final class NumberClassifier {

    private NumberClassifier() {
        // Evita instanciación
    }

    public static boolean isPrime(int n) {
        if (n < 2) { return false; }

        if (n == 2) { return true;}

        if (n % 2 == 0) { return false; }

        int limit = (int) Math.sqrt(n);
        for (int i = 3; i <= limit; i += 2) {
            if (n % i == 0) {
                return false;
            }
        }

        return true;
    }

    public static ConsumerType classify(int n) {
        if (isPrime(n)) { return ConsumerType.PRIME; }

        if (n % 2 == 0) { return ConsumerType.EVEN; }

        return ConsumerType.ODD;
    }
}