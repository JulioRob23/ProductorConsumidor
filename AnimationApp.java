import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class AnimationApp extends Application {


    private int producerPointerPosition = -1;
    private int evenPointerPosition = -1;
    private int oddPointerPosition = -1;
    private int primePointerPosition = -1;

    private java.util.List<BufferCellView> bufferCells;
    
    private Thread eventConsumerThread;
    private volatile boolean consumeEvents;

    private Config config;
    private EventLogger logger;
    private AnimationEventBus eventBus;
    private Thread simulationThread;

    private Label simulationStatusLabel;
    private Label occupancyLabel;
    private Label currentEventLabel;

    private HBox bufferBox;

    private VBox producerPanel;
    private VBox evenConsumerPanel;
    private VBox oddConsumerPanel;
    private VBox primeConsumerPanel;

    private Label producerStateLabel;
    private Label producerLastPositionLabel;
    private Label producerTurnLabel;

    private Label evenStateLabel;
    private Label evenSumLabel;
    private Label evenLastPositionLabel;
    private Label evenTurnLabel;

    private Label oddStateLabel;
    private Label oddSumLabel;
    private Label oddLastPositionLabel;
    private Label oddTurnLabel;

    private Label primeStateLabel;
    private Label primeSumLabel;
    private Label primeLastPositionLabel;
    private Label primeTurnLabel;

    private ListView<String> eventHistoryList;

    private Button startButton;
    private Button pauseButton;
    private Button resumeButton;
    private Slider speedSlider;
    private volatile boolean animationPaused = false;
    private final Object pauseLock = new Object();

    @Override
    public void start(Stage stage) {
        
        bufferCells = new java.util.ArrayList<>();
        config = Config.defaultConfig();
        logger = new EventLogger();
        eventBus = new AnimationEventBus();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        VBox topSection = buildTopSection();
        VBox centerSection = buildCenterSection();
        VBox bottomSection = buildBottomSection();

        ScrollPane centerScroll = new ScrollPane(centerSection);
        centerScroll.setFitToWidth(true);
        centerScroll.setPannable(true);

        root.setTop(topSection);
        root.setCenter(centerScroll);
        root.setBottom(bottomSection);

        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("Productor-Consumidor - Animación");
        stage.setScene(scene);
        stage.show();
    }

    private void updatePointerView(AnimationSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }

        producerPointerPosition = snapshot.getProducerLastPosition();
        evenPointerPosition = snapshot.getEvenLastPosition();
        oddPointerPosition = snapshot.getOddLastPosition();
        primePointerPosition = snapshot.getPrimeLastPosition();

        for (int i = 0; i < bufferCells.size(); i++) {
            StringBuilder sb = new StringBuilder();

            sb.append(i == producerPointerPosition ? "P " : ". ");
            sb.append(i == evenPointerPosition ? "E " : ". ");
            sb.append(i == oddPointerPosition ? "O " : ". ");
            sb.append(i == primePointerPosition ? "PR" : ".");

            BufferCellView cell = bufferCells.get(i);
            cell.getPointerLabel().setText(sb.toString());
        }
    }
    
    private void startSimulation() {
        if (simulationThread != null && simulationThread.isAlive()) {
            eventHistoryList.getItems().add("La simulación ya está corriendo.");
            return;
        }

        simulationStatusLabel.setText("Estado: Ejecutando");
        currentEventLabel.setText("Evento actual: Lanzando simulación...");
        eventHistoryList.getItems().add("Simulación iniciada desde la interfaz.");

        animationPaused = false;
        consumeEvents = true;

        startButton.setDisable(true);
        pauseButton.setDisable(false);
        resumeButton.setDisable(true);

        startEventConsumer();

        SimulationRunner runner = new SimulationRunner(config, eventBus, logger);
        simulationThread = new Thread(runner, "SimulationRunner-Thread");
        simulationThread.setDaemon(true);
        simulationThread.start();

        startButton.setDisable(true);
    }

    private void startEventConsumer() {
        eventConsumerThread = new Thread(() -> {
            while (consumeEvents) {
                try {
                    synchronized (pauseLock) {
                        while (animationPaused) {
                            pauseLock.wait();
                        }
                    }
                    AnimationEvent event = eventBus.take();

                    long delay = (long) speedSlider.getValue();
                    Thread.sleep(delay);

                    javafx.application.Platform.runLater(() -> processEvent(event));

                    if (event.getEventType() == EventType.SIMULATION_FINISHED) {
                        consumeEvents = false;
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "EventConsumer-Thread");

        eventConsumerThread.setDaemon(true);
        eventConsumerThread.start();
    }

    private String colorToHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) Math.round(color.getRed() * 255),
                (int) Math.round(color.getGreen() * 255),
                (int) Math.round(color.getBlue() * 255));
    }

    private void applyCellStyle(BufferCellView cell, Color color) {
        String hex = colorToHex(color);
        cell.getRoot().setStyle(
                "-fx-background-color: " + hex + ";" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;" +
                "-fx-border-color: #888888;"
        );
    }

    private void processEvent(AnimationEvent event) {
        if (event == null) {
            return;
        }

        AnimationSnapshot snapshot = event.getSnapshot();

        currentEventLabel.setText("Evento actual: " + event.getMessage());

        eventHistoryList.getItems().add(event.getMessage());
        if (eventHistoryList.getItems().size() > 100) {
            eventHistoryList.getItems().remove(0);
        }

        if (snapshot != null) {
            occupancyLabel.setText("Ocupación: " + snapshot.getOccupiedCount() + " / " + snapshot.getBufferCapacity());

            producerStateLabel.setText("Estado: " + snapshot.getProducerState());
            producerLastPositionLabel.setText("LastPosition: " + snapshot.getProducerLastPosition());

            evenStateLabel.setText("Estado: " + snapshot.getEvenState());
            evenSumLabel.setText("Suma: " + snapshot.getEvenSum());
            evenLastPositionLabel.setText("LastPosition: " + snapshot.getEvenLastPosition());

            oddStateLabel.setText("Estado: " + snapshot.getOddState());
            oddSumLabel.setText("Suma: " + snapshot.getOddSum());
            oddLastPositionLabel.setText("LastPosition: " + snapshot.getOddLastPosition());

            primeStateLabel.setText("Estado: " + snapshot.getPrimeState());
            primeSumLabel.setText("Suma: " + snapshot.getPrimeSum());
            primeLastPositionLabel.setText("LastPosition: " + snapshot.getPrimeLastPosition());

            updateBufferView(snapshot);
            updatePointerView(snapshot);
        }

        switch (event.getEventType()) {
            case SIMULATION_STARTED: simulationStatusLabel.setText("Estado: Ejecutando");
            case SIMULATION_FINISHED: {
                simulationStatusLabel.setText("Estado: Finalizado");
                currentEventLabel.setText("Evento actual: Simulación finalizada");
                startButton.setDisable(false);
                pauseButton.setDisable(true);
                resumeButton.setDisable(true);
            }
            default: {
                // por ahora no hacemos nada extra aquí
            }
        }
    }

    private VBox buildTopSection() {
        Label titleLabel = new Label("Animación Productor-Consumidor");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        simulationStatusLabel = new Label("Estado: Esperando inicio");
        occupancyLabel = new Label("Ocupación buffer: 0 / " + config.getBufferSize());
        currentEventLabel = new Label("Evento actual: ---");

        HBox infoBar = new HBox(30, simulationStatusLabel, occupancyLabel, currentEventLabel);
        infoBar.setAlignment(Pos.CENTER_LEFT);
        infoBar.setPadding(new Insets(10));
        infoBar.setStyle(
                "-fx-background-color: #f4f4f4;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;" +
                "-fx-border-color: #d0d0d0;"
        );

        VBox topSection = new VBox(10, titleLabel, infoBar);
        topSection.setPadding(new Insets(0, 0, 15, 0));

        return topSection;
    }

    private VBox buildCenterSection() {
        VBox centerSection = new VBox(20);
        centerSection.setAlignment(Pos.TOP_CENTER);

        Label bufferTitle = new Label("Buffer Compartido");
        bufferTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        bufferBox = new HBox(10);
        bufferBox.setAlignment(Pos.CENTER);
        bufferBox.setPadding(new Insets(10));

        // Por ahora lo dejamos con 4 celdas de ejemplo.
        // Luego esto se volverá dinámico según el tamaño del buffer real.
        for (int i = 0; i < config.getBufferSize(); i++) {
            BufferCellView cellView = createBufferCell(i, "_", Color.LIGHTGRAY);
            bufferCells.add(cellView);
            bufferBox.getChildren().add(cellView.getRoot());
        }

        HBox actorPanels = new HBox(20);
        actorPanels.setAlignment(Pos.TOP_CENTER);

        producerPanel = buildProducerPanel();

        VBox consumersColumn = new VBox(15);
        consumersColumn.setAlignment(Pos.TOP_CENTER);

        evenConsumerPanel = buildConsumerPanel("Consumer-EVEN", "#4A90E2");
        oddConsumerPanel = buildConsumerPanel("Consumer-ODD", "#F5A623");
        primeConsumerPanel = buildConsumerPanel("Consumer-PRIME", "#D0021B");

        consumersColumn.getChildren().addAll(
                evenConsumerPanel,
                oddConsumerPanel,
                primeConsumerPanel
        );

        actorPanels.getChildren().addAll(producerPanel, consumersColumn);

        centerSection.getChildren().addAll(bufferTitle, bufferBox, actorPanels);
        return centerSection;
    }

    private VBox buildBottomSection() {
        Label historyTitle = new Label("Historial de eventos");
        historyTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        eventHistoryList = new ListView<>();
        eventHistoryList.setPrefHeight(180);

        HBox controls = new HBox(15);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setPadding(new Insets(10, 0, 0, 0));

        startButton = new Button("Iniciar");
        pauseButton = new Button("Pausar animación");
        resumeButton = new Button("Reanudar");

        speedSlider = new Slider(0.00001, 1000, 120);
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(50);
        speedSlider.setMinorTickCount(4);
        speedSlider.setBlockIncrement(10);

        startButton = new Button("Iniciar");
        pauseButton = new Button("Pausar animación");
        resumeButton = new Button("Reanudar");

        pauseButton.setDisable(true);
        resumeButton.setDisable(true);

        startButton.setOnAction(e -> startSimulation());
        pauseButton.setOnAction(e -> pauseAnimation());
        resumeButton.setOnAction(e -> resumeAnimation());

        VBox sliderBox = new VBox(
                new Label("Velocidad animación (ms por evento)"),
                speedSlider
        );
        sliderBox.setSpacing(5);

        controls.getChildren().addAll(startButton, pauseButton, resumeButton, sliderBox);

        VBox bottomSection = new VBox(10, historyTitle, eventHistoryList, controls);
        bottomSection.setPadding(new Insets(15, 0, 0, 0));

        return bottomSection;
    }

    private VBox buildProducerPanel() {
        Label title = new Label("Producer");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        producerStateLabel = new Label("Estado: ACTIVE");
        producerLastPositionLabel = new Label("LastPosition: 0");

        VBox panel = new VBox(8,
                title,
                producerStateLabel,
                producerLastPositionLabel
        );

        panel.setPadding(new Insets(12));
        panel.setPrefWidth(260);
        panel.setStyle(
                "-fx-background-color: #e8f5e9;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: #81c784;"
        );

        return panel;
    }

    private VBox buildConsumerPanel(String titleText, String borderColor) {
        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label stateLabel = new Label("Estado: ACTIVE");
        Label sumLabel = new Label("Suma: 0");
        Label lastPositionLabel = new Label("LastPosition: 0");

        VBox panel = new VBox(8, title, stateLabel, sumLabel, lastPositionLabel);
        panel.setPadding(new Insets(12));
        panel.setPrefWidth(300);
        panel.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: " + borderColor + ";"
        );

        if (titleText.equals("Consumer-EVEN")) {
            evenStateLabel = stateLabel;
            evenSumLabel = sumLabel;
            evenLastPositionLabel = lastPositionLabel;
        } else if (titleText.equals("Consumer-ODD")) {
            oddStateLabel = stateLabel;
            oddSumLabel = sumLabel;
            oddLastPositionLabel = lastPositionLabel;
        } else if (titleText.equals("Consumer-PRIME")) {
            primeStateLabel = stateLabel;
            primeSumLabel = sumLabel;
            primeLastPositionLabel = lastPositionLabel;
        }

        return panel;
    }

    private BufferCellView createBufferCell(int index, String value, Color color) {
        Label pointerLabel = new Label("P  E  O  PR");
        pointerLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666666;");


        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox cell = new VBox(6, pointerLabel, valueLabel);
        cell.setAlignment(Pos.CENTER);
        cell.setPrefSize(90, 100);
        
        BufferCellView cellView = new BufferCellView(cell, pointerLabel, valueLabel);
        applyCellStyle(cellView, color);

        return cellView;
    }

    private static class BufferCellView {
        private final VBox root;
        private final Label pointerLabel;
        private final Label valueLabel;

        public BufferCellView(VBox root, Label pointerLabel, Label valueLabel) {
            this.root = root;
            this.pointerLabel = pointerLabel;
            this.valueLabel = valueLabel;
        }

        public VBox getRoot() {
            return root;
        }

        public Label getPointerLabel() {
            return pointerLabel;
        }
        public Label getValueLabel() {
            return valueLabel;
        }
    }

    private void updateBufferView(AnimationSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }

        String raw = snapshot.getBufferSnapshot();
        if (raw == null || raw.length() < 2) {
            return;
        }

        String content = raw.substring(1, raw.length() - 1).trim();
        if (content.isEmpty()) {
            return;
        }

        String[] tokens = content.split("\\s+");

        for (int i = 0; i < bufferCells.size() && i < tokens.length; i++) {
            BufferCellView cell = bufferCells.get(i);
            String token = tokens[i];

            cell.getValueLabel().setText(token);

            Color color;
            if ("_".equals(token)) {
                color = Color.LIGHTGRAY;
            } else {
                try {
                    int value = Integer.parseInt(token);
                    ConsumerType type = NumberClassifier.classify(value);

                    switch (type) {
                        case EVEN: color = Color.DARKBLUE;
                        case ODD: color = Color.ORANGE;
                        case PRIME: color = Color.TOMATO;
                        default: color = Color.LIGHTGRAY;
                    }
                } catch (NumberFormatException e) {
                    color = Color.LIGHTGRAY;
                }
            }

            applyCellStyle(cell, color);
        }
    }

    private void pauseAnimation() {
        animationPaused = true;
        currentEventLabel.setText("Evento actual: Animación pausada");
        eventHistoryList.getItems().add("Animación pausada.");

        pauseButton.setDisable(true);
        resumeButton.setDisable(false);
    }

    private void resumeAnimation() {
        synchronized (pauseLock) {
            animationPaused = false;
            pauseLock.notifyAll();
        }

        currentEventLabel.setText("Evento actual: Animación reanudada");
        eventHistoryList.getItems().add("Animación reanudada.");

        pauseButton.setDisable(false);
        resumeButton.setDisable(true);
    }
    public static void main(String[] args) {
        launch(args);
    }
}