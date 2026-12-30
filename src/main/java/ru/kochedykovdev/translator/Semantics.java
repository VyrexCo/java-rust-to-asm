package ru.kochedykovdev.translator;

import java.util.ArrayList;

class Semantics {
    ArrayList<Variable> variables = new ArrayList<>();
    ArrayList<Expression> commands = new ArrayList<>();
    ArrayList<Expression> formulas = new ArrayList<>();
    ArrayList<String> warnings = new ArrayList<>();
    Arithmetic input;

    void checkVariables(Token[] tokens) {
        input = new Arithmetic(tokens);
        input.skipHeader();
        while (!input.is("}")) {
            readStatement();
        }
        for (Variable variable : variables) {
            if (variable.type.isEmpty()) {
                variable.type = "i32";
            }
            if (!variable.used) {
                String name = variable.name;
                warnings.add("Свойство \"" + name + "\" объявлено, но его значение не было прочитано.");
            }
        }
        for (Expression formula : formulas) {
            input.calculateFormula(formula);
        }
    }

    void calculateValues() {
        for (Expression command : commands) {
            Variable variable = command.target;
            long number = result(command);
            variable.value = number;
        }
    }

    long result(Expression expression) {
        long number = input.calculateFormula(expression);
        if (!expression.isMatch) {
            return number;
        }
        for (Branch branch : expression.branches) {
            if (branch.matches(number)) {
                return result(branch.value);
            }
        }
        throw new IllegalArgumentException("Не удалось найти подходящую ветвь выражения \"match\".");
    }

    void readStatement() {
        boolean declaration = input.is("let");
        Variable variable;

        if (declaration) {
            input.skip("let");
            variable = new Variable();

            if (input.is("mut")) {
                variable.mutable = true;
                input.skip("mut");
            }

            Token name = input.nextToken();
            variable.name = name.text;
            if (findVariable(name.text) != null) {
                throw name.error("Повторяющийся идентификатор \"" + name.text + "\".");
            }

            if (input.is(":")) {
                input.skip(":");
                Token type = input.nextToken();
                variable.type = type.text;
            }
        } else {
            Token name = input.nextToken();
            variable = findVariable(name.text);
            if (variable == null) {
                throw name.error("Не удается найти имя \"" + name.text + "\".");
            }
            if (!variable.mutable) {
                throw name.error("Не удается задать значение для \"" + name.text + "\", так как переменная объявлена без \"mut\".");
            }
        }

        input.skip("=");
        Expression command = readValue(variable);
        input.skip(";");

        command.declaration = declaration;
        commands.add(command);
        if (declaration) {
            variables.add(variable);
        }
    }

    Variable findVariable(String name) {
        for (Variable variable : variables) {
            if (variable.name.equals(name)) {
                return variable;
            }
        }
        return null;
    }

    Expression readValue(Variable variable) {
        Expression value = new Expression();
        value.target = variable;
        value.numberType = variable;

        if (input.is("match")) {
            input.skip("match");
            value.isMatch = true;
            value.numberType = new Variable();
        }

        int start = input.position;
        value.formula = input.sum();
        int end = input.position;

        for (int i = start; i < end; i++) {
            Token word = input.tokens[i];
            if (word.type.equals("id")) {
                Variable other = findVariable(word.text);
                if (other == null) {
                    throw word.error("Не удается найти имя \"" + word.text + "\".");
                }
                word.variable = other;
                other.used = true;
                value.numberType.sameTypeAs(other, word);
            }
        }
        formulas.add(value);

        if (value.isMatch) {
            readMatch(value);
        }
        return value;
    }

    void readMatch(Expression value) {
        input.skip("{");
        boolean hasDefault = false;
        ArrayList<Range> seen = new ArrayList<>();

        while (!input.is("}")) {
            Token start = input.currentToken();
            Branch branch = new Branch();
            boolean repeated = false;

            if (input.is("_")) {
                branch.isDefault = true;
                input.skip("_");
            } else {
                repeated = readRanges(branch, seen);
            }

            if (hasDefault || repeated) {
                warnings.add(start.pos() + " Обнаружен недостижимый код.");
            }
            if (branch.isDefault) {
                hasDefault = true;
            }

            input.skip("=>");
            branch.value = readValue(value.target);
            value.branches.add(branch);
            if (input.is(",")) {
                input.skip(",");
            }
        }

        if (!hasDefault) {
            throw input.currentToken().error("В выражении \"match\" отсутствует ветвь \"_\".");
        }
        input.skip("}");
    }

    boolean readRanges(Branch branch, ArrayList<Range> seen) {
        boolean allRepeated = true;
        while (!input.is("=>")) {
            Token first = input.nextToken();
            Range range = new Range();
            range.from = first.value;
            range.to = first.value;

            if (input.is("..=")) {
                input.skip("..=");
                Token last = input.nextToken();
                range.to = last.value;
            }
            if (range.from > range.to) {
                throw first.error("Начало диапазона не может быть больше его конца.");
            }

            if (!range.alreadyUsed(seen)) {
                allRepeated = false;
            }
            branch.ranges.add(range);
            if (input.is("|")) {
                input.skip("|");
            }
        }
        seen.addAll(branch.ranges);
        return allRepeated;
    }
}

class Variable {
    String name;
    String type = "";
    Long value;
    boolean mutable = false;
    boolean used = false;
    ArrayList<Variable> sameType = new ArrayList<>();

    Variable() {
        sameType.add(this);
    }

    void sameTypeAs(Variable other, Token word) {
        if (sameType == other.sameType) {
            return;
        }

        if (type.isEmpty()) {
            type = other.type;
        }
        if (!other.type.isEmpty() && !type.equals(other.type)) {
            throw word.error("Тип \"" + other.type + "\" не может быть назначен для типа \"" + type + "\".");
        }

        sameType.addAll(other.sameType);
        for (Variable variable : sameType) {
            variable.type = type;
            variable.sameType = sameType;
        }
    }
}

class Expression {
    boolean declaration;
    Variable target;
    Variable numberType;
    Token formula;
    boolean isMatch;
    ArrayList<Branch> branches = new ArrayList<>();
}

class Branch {
    boolean isDefault;
    ArrayList<Range> ranges = new ArrayList<>();
    Expression value;

    boolean matches(long number) {
        if (isDefault) {
            return true;
        }
        for (Range range : ranges) {
            if (number >= range.from && number <= range.to) {
                return true;
            }
        }
        return false;
    }
}

class Range {
    int from;
    int to;

    boolean alreadyUsed(ArrayList<Range> seen) {
        for (Range old : seen) {
            if (old.from <= from && old.to >= to) {
                return true;
            }
        }
        return false;
    }
}
