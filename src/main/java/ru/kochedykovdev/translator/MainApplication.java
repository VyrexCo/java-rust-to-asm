package ru.kochedykovdev.translator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class MainApplication extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage window) throws IOException {
        URL file = getClass().getResource("main-view.fxml");
        Parent form = FXMLLoader.load(file);
        Scene scene = new Scene(form);

        window.setTitle("Транслятор с подмножества языка Rust в ассемблер x86-64");
        window.setScene(scene);
        window.setMinWidth(820);
        window.setMinHeight(425);
        window.show();
    }
}
