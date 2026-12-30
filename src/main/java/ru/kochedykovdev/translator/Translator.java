package ru.kochedykovdev.translator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

class Translator {
    Lexer lexer = new Lexer();
    Grammar grammar = new Grammar();
    Semantics semantics = new Semantics();
    AsmGenerator generator = new AsmGenerator();

    Token[] tokens;
    String asmCode;

    Translator(String text) throws IOException {
        tokens = lexer.findTokens(text);
        grammar.checkSyntax(tokens, lexer.end);
        semantics.checkVariables(tokens);
        asmCode = generator.makeAsm(semantics);
    }

    /*
    public static void main(String[] args) {
        try {
            translateFile(args);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (StackOverflowError e) {
            System.err.println("Превышена допустимая глубина вложенности выражения.");
            System.exit(1);
        }
    }

    static void translateFile(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Ожидался один файл с расширением \".rs\".");
        }
        String fileName = args[0];
        if (!fileName.endsWith(".rs")) {
            throw new IllegalArgumentException("Файл \"" + fileName + "\" имеет неподдерживаемое расширение. Ожидалось \".rs\".");
        }

        Path input = Paths.get(fileName);
        String text;
        try {
            byte[] bytes = Files.readAllBytes(input);
            text = new String(bytes, StandardCharsets.UTF_8);
        } catch (java.nio.file.NoSuchFileException e) {
            throw new IOException("Файл \"" + input + "\" не найден.");
        } catch (IOException e) {
            throw new IOException("Невозможно прочитать файл \"" + input + "\".");
        }
        text = text.replace("\uFEFF", "");
        Translator translator = new Translator(text);

        int dot = fileName.lastIndexOf(".");
        String folderName = fileName.substring(0, dot);
        Path folder = Paths.get(folderName);
        Path file = folder.resolve("Main.asm");
        try {
            Files.createDirectories(folder);
            byte[] bytes = translator.asmCode.getBytes(StandardCharsets.UTF_8);
            Files.write(file, bytes);
        } catch (IOException e) {
            throw new IOException("Не удалось записать файл \"" + file + "\": \"" + e.getMessage() + "\".");
        }

        System.out.println(file);
        System.out.print(translator.asmCode);
    }
    */
}
