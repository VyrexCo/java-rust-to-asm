package ru.kochedykovdev.translator;

import java.util.ArrayList;

class Lexer {
    String code;
    int position = 0;
    int row = 1;
    int column = 1;
    int nameLimit = 15;

    Token end = new Token();
    Token[] findTokens(String text) {
        code = text;
        position = 0;
        row = 1;
        column = 1;
        ArrayList<Token> words = new ArrayList<>();

        while (position < code.length()) {
            char c = code.charAt(position);
            if (c == '\n') {
                row++;
                column = 1;
                position++;
            } else if (c == ' ' || c == '\t' || c == '\r') {
                column++;
                position++;
            } else {
                Token word = readToken(c);
                words.add(word);
                column += word.text.length();
            }
        }
        end.position = position;
        end.text = "конец файла";
        end.type = "конец файла";
        end.row = row;
        end.column = column;
        return words.toArray(new Token[words.size()]);
    }

    Token readToken(char c) {
        Token word = new Token();
        word.row = row;
        word.column = column;
        word.position = position;
        if (isLetter(c)) {
            word.text = readWord();
            word.type = "id";
            if (word.text.length() > nameLimit) {
                throw word.error("Превышена максимальная длина идентификатора (" + word.text.length() + " > " + nameLimit + ").");
            }
            if (isKeyword(word.text)) {
                word.type = word.text;
            }
        } else if (isDigit(c)) {
            readNumber(word);
        } else {
            readSign(word);
        }
        return word;
    }

    boolean isLetter(char c) {
        if (c >= 'a' && c <= 'z') return true;
        if (c >= 'A' && c <= 'Z') return true;
        return c == '_';
    }

    boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    boolean isKeyword(String word) {
        String[] keywords = {"fn", "main", "let", "mut", "i32", "i64", "match", "_"};
        for (String key : keywords) {
            if (word.equals(key)) {
                return true;
            }
        }
        return false;
    }

    String readWord() {
        int start = position;
        while (position < code.length()) {
            char c = code.charAt(position);
            if (isLetter(c) || isDigit(c)) {
                position++;
            } else {
                break;
            }
        }
        return code.substring(start, position);
    }

    void readNumber(Token word) {
        word.text = readWord();
        word.type = "lit";
        for (int i = 0; i < word.text.length(); i++) {
            char c = word.text.charAt(i);
            if (isLetter(c)) {
                throw word.error("Идентификатор или ключевое слово не может следовать непосредственно за числовым литералом.");
            }
        }

        try {
            word.value = Integer.parseInt(word.text);
        } catch (NumberFormatException e) {
            throw word.error("Числовой литерал не может превышать 2147483647.");
        }

        if (word.value < 32768) {
            word.bytes = 2;
        } else {
            word.bytes = 4;
        }
    }

    void readSign(Token word) {
        if (code.startsWith("..=", position)) {
            word.text = "..=";
        } else if (code.startsWith("=>", position)) {
            word.text = "=>";
        } else {
            word.text = String.valueOf(code.charAt(position));
            String signs = "(){}:=;,|+*/-";
            if (!signs.contains(word.text)) {
                throw word.error("Недопустимый символ.");
            }
        }
        word.type = word.text;
        position += word.text.length();
    }

    String tokenTable(Token[] tokens) {
        String table = "Позиция  Текст            Тип    Байт\n";
        for (Token word : tokens) {
            String bytes = "";
            if (word.type.equals("lit")) {
                bytes = String.valueOf(word.bytes);
            }
            table += String.format("%-9s%-17s%-7s%s%n", word.pos(), word.text, word.type, bytes);
        }
        return table;
    }
}
