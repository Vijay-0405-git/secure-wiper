package com.securewiper;

import com.securewiper.core.CertificateGenerator;
import com.securewiper.core.DataWiper;
import com.securewiper.core.DatabaseManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Map;

public class App extends Application {

    private final DataWiper wiper = new DataWiper();
    private final CertificateGenerator certGen = new CertificateGenerator();
    private final DatabaseManager db = new DatabaseManager();

    @Override
    public void start(Stage stage) {
        Label status = new Label("Select a file to wipe.");
        Button chooseBtn = new Button("Choose File");
        Button wipeBtn = new Button("Wipe File");
        ProgressBar progress = new ProgressBar(0);
        TextArea logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(150);

        final FileChooser fileChooser = new FileChooser();
        final File[] selectedFile = new File[1];

        chooseBtn.setOnAction(e -> {
            selectedFile[0] = fileChooser.showOpenDialog(stage);
            if (selectedFile[0] != null) {
                status.setText("Selected: " + selectedFile[0].getName());
            }
        });

        wipeBtn.setOnAction(e -> {
            if (selectedFile[0] == null) {
                status.setText("No file selected!");
                return;
            }

            // Set progress callback for DataWiper
            wiper.setProgressCallback((msg, prog) -> Platform.runLater(() -> {
                status.setText(msg);
                progress.setProgress(prog);
                logArea.appendText(msg + "\n");
            }));

            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    wiper.wipe(selectedFile[0]);

                    // Generate certificate files in a specific folder
                    File outputDir = new File("certificates");
                    if (!outputDir.exists()) outputDir.mkdirs();

                    File jsonFile = new File(outputDir, "wipe_certificate.json");
                    File pdfFile = new File(outputDir, "wipe_certificate.pdf");

                    Map<String, Object> cert = certGen.generateCertificate(selectedFile[0]);
                    certGen.saveAsJSON(cert, jsonFile);
                    certGen.saveAsPDF(cert, pdfFile);
                    db.saveCertificate(cert);

                    Platform.runLater(() -> {
                        logArea.appendText("Certificates generated:\n");
                        logArea.appendText("JSON: " + jsonFile.getAbsolutePath() + "\n");
                        logArea.appendText("PDF : " + pdfFile.getAbsolutePath() + "\n");
                        status.setText("Wipe complete! Certificates saved.");
                    });

                    return null;
                }
            };

            new Thread(task).start();
        });

        VBox root = new VBox(10, chooseBtn, wipeBtn, progress, status, logArea);
        Scene scene = new Scene(root, 500, 400);
        stage.setScene(scene);
        stage.setTitle("Secure Wiper App");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
