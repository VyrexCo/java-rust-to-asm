module ru.kochedykovdev.translator {
    requires javafx.controls;
    requires javafx.fxml;

    opens ru.kochedykovdev.translator to javafx.fxml;
    exports ru.kochedykovdev.translator;
}
