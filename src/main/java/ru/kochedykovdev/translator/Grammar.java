package ru.kochedykovdev.translator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

class Grammar {
    Token[] tokens;
    Token end;

    int tokensRead = 0;
    ArrayList<Rule> rules = new ArrayList<>();

    int count = 0;
    String numbers = "";
    String steps = "";

    void checkSyntax(Token[] words, Token endOfFile) throws IOException {
        tokens = words;
        end = endOfFile;
        loadRules();

        checkRule("<программа>");

        if (tokensRead != tokens.length) {
            throw tokens[tokensRead].error("Ожидался конец файла.");
        }
    }

    void checkRule(String name) {
        Token word = currentToken();
        Rule rule = choose(name, word);
        showStep(rule, word);

        for (String symbol : rule.parts) {
            if (symbol.equals("ε")) {
                return;
            }

            if (symbol.startsWith("<")) {
                checkRule(symbol);
            } else {
                checkToken(symbol);
            }
        }
    }

    Token currentToken() {
        if (tokensRead == tokens.length) {
            return end;
        }
        return tokens[tokensRead];
    }

    void checkToken(String expectedType) {
        Token word = currentToken();
        if (!word.type.equals(expectedType)) {
            throw word.error(expectedToken(expectedType));
        }

        tokensRead++;
    }

    Rule choose(String name, Token word) {

        for (Rule rule : rules) {
            if (rule.name.equals(name)) {
                if (rule.input.equals(word.type)) {
                    return rule;
                }
            }
        }
        throw word.error(missingRule(name));
    }

    String missingRule(String name) {
        if (name.equals("<выраж>") || name.equals("<арифм>") ||
                name.equals("<слаг>") || name.equals("<множ>")) {
            return "Ожидалось выражение.";
        }
        if (name.equals("<спис_опер>") || name.equals("<опер>")) {
            return "Ожидалось объявление или оператор.";
        }
        if (name.equals("<имя>")) {
            return "Ожидался идентификатор или \"mut\".";
        }
        if (name.equals("<атом>") || name.equals("<варианты>")) {
            return "Ожидалось число.";
        }

        String expected = "";
        for (Rule rule : rules) {
            if (rule.name.equals(name)) {
                if (!expected.isEmpty()) {
                    expected += " или ";
                }
                expected += label(rule.input);
            }
        }
        return "Ожидалось " + expected + ".";
    }

    String label(String type) {
        if (type.equals("id")) return "идентификатор";
        if (type.equals("lit")) return "число";
        return "\"" + type + "\"";
    }

    String expectedToken(String type) {
        if (type.equals("id")) return "Ожидался идентификатор.";
        return "Ожидалось " + label(type) + ".";
    }

    void loadRules() throws IOException {
        Path file = Paths.get("rules.txt");
        if (!Files.exists(file)) throw new IOException("Файл \"rules.txt\" не найден.");
        if (!Files.isReadable(file)) throw new IOException("Невозможно прочитать файл \"rules.txt\".");
        for (String line : Files.readAllLines(file)) {
            line = line.replace("\uFEFF", "");
            String[] columns = line.split("\t");
            String[] sides = columns[1].split(" ::= ");

            String number = columns[0];
            String name = sides[0];
            String rightSide = sides[1].replace("'|'", "|");
            String[] select = columns[2].split(" ");
            String action = "";
            if (columns.length > 3) {
                action = columns[3];
            }

            for (String type : select) {
                Rule rule = new Rule();
                rule.number = number;
                rule.name = name;
                rule.parts = rightSide.split(" ");
                rule.input = type;
                rule.action = action;
                addRule(rule);
            }
        }
    }

    void addRule(Rule rule) {
        for (Rule old : rules) {
            if (old.name.equals(rule.name) && old.input.equals(rule.input)) {
                throw new IllegalArgumentException("Для " + rule.name + " при входе \"" + rule.input + "\" задано несколько правил.");
            }
        }
        rules.add(rule);
    }

    void showStep(Rule rule, Token word) {
        count++;
        numbers += String.format("%3s", rule.number);
        if (count % 12 == 0) {
            numbers += "\n";
        }
        steps += String.format("%-8s%-16s%2s  %s%n",
                word.pos(), word.text, rule.number, rule.action);
    }

    String log() {
        String title = "Правила LL(1)\n";
        String header = "\n\nПозиция Вход             №  Действие (rules.txt)\n";
        return title + numbers + header + steps;
    }
}

class Rule {
    String number;
    String name;
    String input;
    String[] parts;
    String action;
}
