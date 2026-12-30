package ru.kochedykovdev.translator;

class Token {
    String text;
    String type;
    int row;
    int column;
    int position;
    int value;
    int bytes;
    Variable variable;
    Token left;
    Token right;

    boolean isValue() {
        return type.equals("lit") || type.equals("id");
    }

    boolean startsWithMinus() {
        if (!type.equals("-")) {
            return false;
        }
        return left.type.equals("lit") && left.value == 0;
    }

    String pos() {
        return row + ":" + column;
    }

    CodeError error(String reason) {
        String message = pos() + "  " + text + ": " + reason;
        return new CodeError(message, position);
    }
}

class CodeError extends IllegalArgumentException {
    int position;

    CodeError(String message, int position) {
        super(message);
        this.position = position;
    }
}
