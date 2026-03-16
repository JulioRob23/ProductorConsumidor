import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class InputReader {

    private InputReader() {
        // Evita instanciación
    }

    public static List<Integer> readNumbers(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("La ruta del archivo no puede estar vacía");
        }

        Path path = Path.of(filePath);

        if (!Files.exists(path)) {
            throw new IOException("El archivo no existe: " + filePath);
        }

        String content = Files.readString(path).trim();
        List<Integer> numbers = new ArrayList<>();

        if (content.isEmpty()) {
            return numbers;
        }

        String[] tokens = content.split("(\\s+|,\\s*)+");
        for (String token : tokens) {
            try {
                numbers.add(Integer.parseInt(token));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El archivo contiene un valor no válido: '" + token + "'", e
                );
            }
        }

        return numbers;
    }
}