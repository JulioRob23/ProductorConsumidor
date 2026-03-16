import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class EventLogger {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public synchronized void log(String actorName, String message) {
        String time = LocalTime.now().format(TIME_FORMAT);
        System.out.println("[" + time + "] [" + actorName + "] " + message);
    }

    public synchronized void log(String message) {
        String time = LocalTime.now().format(TIME_FORMAT);
        System.out.println("[" + time + "] " + message);
    }
}