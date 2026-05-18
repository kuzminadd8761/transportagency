import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class TransportAgencyFX extends Application {
    private TransportAgency agency;
    private boolean isRunning;
    private Thread simulationThread;
    private Label totalIncomeLabel, incomeRoadLabel, incomeRailLabel, incomeAirLabel;
    private Label weatherLossesLabel, accidentRoadLabel, accidentRailLabel, accidentAirLabel;
    private Label highwayIncomeLabel, regularIncomeLabel;
    private TextArea logArea;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        agency = new TransportAgency();
        agency.setUI(this);
        setupTestData();
        isRunning = false;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f0f7f0;");

        root.setTop(createButtonPanel());
        logArea = createLogArea();
        root.setCenter(logArea);
        root.setRight(createStatsPanel());
        root.setBottom(createBottomPanel());

        Scene scene = new Scene(root, 1250, 750);
        primaryStage.setTitle("транспортное агентство - симуляция");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> stopSimulation());
        primaryStage.show();
    }

    private void setupTestData() {
        City moscow = new City("Москва", CitySize.large);
        City spb = new City("Санкт-Петербург", CitySize.large);
        City kazan = new City("Казань", CitySize.medium);
        City tver = new City("Тверь", CitySize.small);
        agency.addCity(moscow);
        agency.addCity(spb);
        agency.addCity(kazan);
        agency.addCity(tver);
        agency.addBranch(new Branch(moscow, "Тверская ул. 1"));
        agency.addBranch(new Branch(spb, "Невский пр. 25"));
        agency.addBranch(new Branch(kazan, "Баумана ул. 10"));
    }

    private HBox createButtonPanel() {
        HBox panel = new HBox(12);
        panel.setPadding(new Insets(12, 12, 12, 12));
        panel.setStyle("-fx-background-color: linear-gradient(#e8f0e8, #c8ddc8); -fx-border-color: #a0b8a0; -fx-border-width: 1;");

        Button startButton = makeGlassButton("старт", "#4caf50");
        Button stopButton = makeGlassButton("стоп", "#f44336");
        Button clearButton = makeGlassButton("очистить лог", "#ff9800");
        Button refreshButton = makeGlassButton("обновить статистику", "#2196f3");

        startButton.setOnAction(e -> startSimulation());
        stopButton.setOnAction(e -> stopSimulation());
        clearButton.setOnAction(e -> logArea.clear());
        refreshButton.setOnAction(e -> updateStatistics());

        panel.getChildren().addAll(startButton, stopButton, clearButton, refreshButton);
        return panel;
    }

    private Button makeGlassButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 18; " +
                        "-fx-background-color: linear-gradient(" + color + ", #2e7d32); " +
                        "-fx-text-fill: white; -fx-background-radius: 8; " +
                        "-fx-effect: dropshadow( gaussian , rgba(0,0,0,0.3) , 4, 0.2 , 1 , 1 );"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 18; " +
                        "-fx-background-color: linear-gradient(#6fbf6f, #3e9f3e); " +
                        "-fx-text-fill: white; -fx-background-radius: 8; " +
                        "-fx-effect: dropshadow( gaussian , rgba(0,0,0,0.4) , 6, 0.3 , 2 , 2 );"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 8 18; " +
                        "-fx-background-color: linear-gradient(" + color + ", #2e7d32); " +
                        "-fx-text-fill: white; -fx-background-radius: 8; " +
                        "-fx-effect: dropshadow( gaussian , rgba(0,0,0,0.3) , 4, 0.2 , 1 , 1 );"
        ));
        return btn;
    }

    private TextArea createLogArea() {
        TextArea area = new TextArea();
        area.setEditable(false);
        area.setPrefHeight(300);
        area.setStyle(
                "-fx-font-family: 'Consolas'; -fx-font-size: 13px; " +
                        "-fx-control-inner-background: #ffffff; " +
                        "-fx-border-color: #b0c4b0; -fx-border-width: 2; -fx-border-radius: 8;"
        );
        return area;
    }

    private VBox createStatsPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #d9ead9; -fx-border-color: #a8c9a8; -fx-border-width: 2; -fx-border-radius: 12;");

        Label title = new Label("статистика");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e4620;");

        totalIncomeLabel = new Label("общий доход: 0 руб");
        incomeRoadLabel = new Label("авто: 0 руб");
        incomeRailLabel = new Label("жд: 0 руб");
        incomeAirLabel = new Label("авиа: 0 руб");
        accidentRoadLabel = new Label("потери аварии авто: 0 руб");
        accidentRailLabel = new Label("потери аварии жд: 0 руб");
        accidentAirLabel = new Label("потери аварии авиа: 0 руб");
        weatherLossesLabel = new Label("потери погода: 0 руб");
        highwayIncomeLabel = new Label("доход скоростные: 0 руб/(т*км)");
        regularIncomeLabel = new Label("доход обычные: 0 руб/(т*км)");

        panel.getChildren().addAll(title, totalIncomeLabel, incomeRoadLabel, incomeRailLabel, incomeAirLabel,
                accidentRoadLabel, accidentRailLabel, accidentAirLabel, weatherLossesLabel,
                highwayIncomeLabel, regularIncomeLabel);
        return panel;
    }

    private HBox createBottomPanel() {
        HBox panel = new HBox(20);
        panel.setPadding(new Insets(8));
        panel.setStyle("-fx-background-color: linear-gradient(#e0ecd0, #c6e0c6); -fx-border-color: #a0b8a0; -fx-border-width: 1 0 0 0;");
        statusLabel = new Label("статус: остановлена");
        statusLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2c5e2c;");
        panel.getChildren().add(statusLabel);
        return panel;
    }

    private void startSimulation() {
        if (isRunning) return;
        isRunning = true;
        statusLabel.setText("статус: запущена");
        logArea.appendText("симуляция запущена...\n");
        simulationThread = new Thread(() -> agency.startSimulation());
        simulationThread.setDaemon(true);
        simulationThread.start();
    }

    private void stopSimulation() {
        if (!isRunning) return;
        isRunning = false;
        statusLabel.setText("статус: остановлена");
        agency.stopSimulation();
        if (simulationThread != null) simulationThread.interrupt();
        logArea.appendText("симуляция остановлена.\n");
        updateStatistics();
    }

    private void updateStatistics() {
        Platform.runLater(() -> {
            totalIncomeLabel.setText(String.format("общий доход: %.2f руб", agency.getTotalIncome()));
            incomeRoadLabel.setText(String.format("авто: %.2f руб", agency.getIncomeRoad()));
            incomeRailLabel.setText(String.format("жд: %.2f руб", agency.getIncomeRail()));
            incomeAirLabel.setText(String.format("авиа: %.2f руб", agency.getIncomeAir()));
            weatherLossesLabel.setText(String.format("потери погода: %.2f руб", agency.getWeatherLosses()));
            accidentRoadLabel.setText(String.format("потери аварии авто: %.2f руб", agency.getAccidentLossesRoad()));
            accidentRailLabel.setText(String.format("потери аварии жд: %.2f руб", agency.getAccidentLossesRail()));
            accidentAirLabel.setText(String.format("потери аварии авиа: %.2f руб", agency.getAccidentLossesAir()));
            double highway = agency.getHighwayTonKm() > 0 ? agency.getHighwayIncome() / agency.getHighwayTonKm() : 0;
            double regular = agency.getRegularRoadTonKm() > 0 ? agency.getRegularRoadIncome() / agency.getRegularRoadTonKm() : 0;
            highwayIncomeLabel.setText(String.format("доход скоростные: %.4f руб/(т*км)", highway));
            regularIncomeLabel.setText(String.format("доход обычные: %.4f руб/(т*км)", regular));
        });
    }

    public void appendLog(String text) {
        Platform.runLater(() -> logArea.appendText(text + "\n"));
    }

    public static void main(String[] args) {
        launch(args);
    }
}