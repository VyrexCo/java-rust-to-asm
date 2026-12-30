package ru.kochedykovdev.translator;

class Arithmetic {
    Token[] tokens;
    int position = 0;

    Arithmetic(Token[] tokens) {
        this.tokens = tokens;
    }

    Token currentToken() {
        return tokens[position];
    }

    boolean is(String type) {
        Token word = tokens[position];
        return word.type.equals(type);
    }

    Token nextToken() {
        Token word = tokens[position];
        position++;
        return word;
    }

    void skip(String type) {
        if (!is(type)) {
            throw currentToken().error("Ожидалось " + type + ".");
        }
        position++;
    }

    void skipHeader() {
        skip("fn");
        skip("main");
        skip("(");
        skip(")");
        skip("{");
    }

    Token sum() {
        Token left = product();

        while (is("+") || is("-")) {
            Token sign = nextToken();
            sign.left = left;
            sign.right = product();
            left = sign;
        }
        return left;
    }

    Token product() {
        Token left = factor();

        while (is("*") || is("/")) {
            Token sign = nextToken();
            sign.left = left;
            sign.right = factor();
            left = sign;
        }
        return left;
    }

    Token factor() {
        if (is("-")) {
            Token minus = nextToken();
            Token zero = new Token();
            zero.value = 0;
            zero.text = "0";
            zero.type = "lit";
            minus.left = zero;
            minus.right = factor();
            return minus;
        }

        if (is("(")) {
            skip("(");
            Token inside = sum();
            skip(")");
            return inside;
        }

        return nextToken();
    }

    Long calculateFormula(Expression expression) {
        boolean is64Bit = expression.numberType.type.equals("i64");
        return value(expression.formula, is64Bit);
    }

    Long value(Token word, boolean is64Bit) {
        if (word.type.equals("lit")) {
            return (long) word.value;
        }
        if (word.type.equals("id")) {
            return word.variable.value;
        }

        Long left = value(word.left, is64Bit);
        Long right = value(word.right, is64Bit);
        Long answer = calculate(left, word, right);
        if (answer != null && !is64Bit) {
            if (answer < Integer.MIN_VALUE || answer > Integer.MAX_VALUE) {
                throw word.error("Результат выходит за пределы типа \"i32\".");
            }
        }
        return answer;
    }

    Long calculate(Long a, Token sign, Long b) {
        if (sign.type.equals("/") && b != null && b == 0) {
            throw sign.error("Деление на ноль недопустимо.");
        }
        if (a == null || b == null) {
            return null;
        }
        try {
            if (sign.type.equals("+")) {
                return Math.addExact(a, b);
            }
            if (sign.type.equals("-")) {
                return Math.subtractExact(a, b);
            }
            if (sign.type.equals("*")) {
                return Math.multiplyExact(a, b);
            }
            if (a == Long.MIN_VALUE && b == -1) {
                throw sign.error("Результат выходит за пределы типа \"i64\".");
            }
            return a / b;
        } catch (ArithmeticException e) {
            throw sign.error("Результат выходит за пределы типа \"i64\".");
        }
    }
}
