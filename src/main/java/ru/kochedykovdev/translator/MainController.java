package ru.kochedykovdev.translator;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MainController {
    @FXML private TextArea input;
    @FXML private TextArea result;
    @FXML private TextArea asmCode;
    @FXML private TextArea tokens;
    @FXML private TextArea rules;
    @FXML private Label fileName;
    @FXML private Label status;
    @FXML private TabPane tabs;

    @FXML
    private void initialize() {
        load(Paths.get("primer1.rs"));
    }

    @FXML
    private void onOpenClick() {
        FileChooser dialog = new FileChooser();
        dialog.setTitle("Открыть программу");
        dialog.setInitialDirectory(new File("."));
        FileChooser.ExtensionFilter filter =
                new FileChooser.ExtensionFilter("Программы", "*.rs", "*.txt");
        dialog.getExtensionFilters().add(filter);
        File file = dialog.showOpenDialog(input.getScene().getWindow());
        if (file != null) {
            load(file.toPath());
        }
    }

    void load(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            String text = new String(bytes, StandardCharsets.UTF_8);
            text = text.replace("\uFEFF", "");
            input.setText(text);
            input.positionCaret(0);
            fileName.setText(path.getFileName().toString());
            translate();
        } catch (java.nio.file.NoSuchFileException e) {
            error("Файл \"" + path + "\" не найден.");
        } catch (java.io.IOException e) {
            error("Невозможно прочитать файл \"" + path + "\".");
        }
    }

    @FXML
    private void onTranslateClick() {
        translate();
    }

    boolean translate() {
        clearResults();
        try {
            String text = input.getText();
            Translator translator = new Translator(text);
            translator.semantics.calculateValues();

            String tokenTable = translator.lexer.tokenTable(translator.tokens);
            String steps = translator.grammar.log();

            showResult(translator);
            tokens.setText(tokenTable);
            rules.setText(steps);
            asmCode.setText(translator.asmCode);

            success("Перевод завершён. Main.asm можно сохранить.");
            return true;
        } catch (CodeError e) {
            error(e.getMessage());
            input.requestFocus();
            input.selectRange(e.position, e.position + 1);
        } catch (Exception e) {
            error(e.getMessage());
        } catch (StackOverflowError e) {
            error("Превышена допустимая глубина вложенности выражения.");
        }
        return false;
    }

    void showResult(Translator translator) {
        Semantics semantics = translator.semantics;
        String table = "Имя              Тип   Значение\n";
        for (Variable variable : semantics.variables) {
            table += String.format("%-17s%-6s%s%n", variable.name, variable.type, variable.value);
        }
        table += "\nЛексем: " + translator.tokens.length;
        table += "\nПрименений правил: " + translator.grammar.count;
        if (!semantics.warnings.isEmpty()) {
            table += "\n\nПредупреждения";
            for (String warning : semantics.warnings) {
                table += "\n" + warning;
            }
        }
        result.setText(table);
        result.positionCaret(0);
    }

    @FXML
    private void onSaveClick() {
        boolean ready = translate();
        if (!ready) {
            return;
        }
        tabs.getSelectionModel().select(1);
        File file = chooseAsmFile();
        if (file == null) {
            status.setText("Сохранение отменено");
            return;
        }
        if (!file.getName().endsWith(".asm")) {
            status.setText("Файл \"" + file.getName() + "\" имеет неподдерживаемое расширение. Ожидалось \".asm\".");
            return;
        }
        try {
            String text = asmCode.getText();
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            Files.write(file.toPath(), bytes);
            success("Сохранено в " + file.getAbsolutePath());
        } catch (Exception e) {
            error("Не удалось записать файл \"" + file.getAbsolutePath() + "\": \"" + e.getMessage() + "\".");
        }
    }

    File chooseAsmFile() {
        FileChooser dialog = new FileChooser();
        dialog.setTitle("Сохранить программу на ассемблере x86-64");
        dialog.setInitialFileName("Main.asm");
        FileChooser.ExtensionFilter filter = new FileChooser.ExtensionFilter("Ассемблер x86-64", "*.asm");
        dialog.getExtensionFilters().add(filter);
        return dialog.showSaveDialog(input.getScene().getWindow());
    }

    void clearResults() {
        result.clear();
        asmCode.clear();
        tokens.clear();
        rules.clear();
        input.deselect();
        tabs.getSelectionModel().selectFirst();
    }

    void success(String text) {
        status.setStyle("-fx-text-fill: #12643d;");
        status.setText(text);
    }

    void error(String text) {
        clearResults();
        if (text == null) {
            text = "Не удалось выполнить команду.";
        }
        status.setStyle("-fx-text-fill: #ac1919;");
        status.setText("Ошибка. " + text);
        result.setText(text.replace(": ", ":\n"));
    }
}
