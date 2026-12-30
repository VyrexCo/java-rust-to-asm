package ru.kochedykovdev.translator;

class AsmGenerator {
    StringBuilder code = new StringBuilder();
    AsmMath math = new AsmMath(this);
    int matchNumber = 0;
    int rangeNumber = 0;

    void line(String text) {
        code.append(text).append("\n");
    }

    void command(String text) {
        line("    " + text);
    }

    String makeAsm(Semantics semantics) {
        line("bits 64");
        line("default rel");
        line("global main");
        line("");
        line("section .data");
        for (Expression value : semantics.commands) {
            if (value.declaration) declare(value);
        }

        line("");
        line("section .text");
        line("main:");
        for (Expression value : semantics.commands) {
            boolean savedInData = value.declaration && constantValue(value) != null;
            if (!savedInData) assign(value);
        }
        command("mov eax, 0");
        command("ret");
        return code.toString();
    }

    String constantValue(Expression value) {
        if (value.isMatch) return null;
        Token word = value.formula;
        if (word.type.equals("lit")) return String.valueOf(word.value);
        if (word.startsWithMinus() && word.right.type.equals("lit")) {
            return String.valueOf(-word.right.value);
        }
        return null;
    }

    void declare(Expression value) {
        String size = "dd";
        if (value.target.type.equals("i64")) size = "dq";
        String start = constantValue(value);
        if (start == null) start = "0";
        line("v_" + value.target.name + " " + size + " " + start);
    }

    void assign(Expression value) {
        String name = "v_" + value.target.name;
        String constant = constantValue(value);
        if (constant != null) {
            String size = "dword";
            if (value.target.type.equals("i64")) size = "qword";
            command("mov " + size + " [" + name + "], " + constant);
            return;
        }

        math.calculate(value);
        if (value.isMatch) {
            writeMatch(value, math.result);
        } else {
            command("mov [" + name + "], " + math.result);
        }
    }

    void writeMatch(Expression value, String key) {
        matchNumber++;
        String prefix = "match" + matchNumber + "_";
        String other = prefix + "other";
        String end = prefix + "end";

        int defaultIndex = 0;
        for (Branch branch : value.branches) {
            if (branch.isDefault) {
                break;
            }
            defaultIndex++;
        }

        for (int i = 0; i < defaultIndex; i++) {
            Branch branch = value.branches.get(i);
            String target = prefix + "case" + (i + 1);
            int lastRange = branch.ranges.size() - 1;
            for (int j = 0; j <= lastRange; j++) {
                Range range = branch.ranges.get(j);
                boolean last = i == defaultIndex - 1 && j == lastRange;
                compare(key, range, target, last, other);
            }
        }
        command("jmp " + other);

        for (int i = 0; i < defaultIndex; i++) {
            Branch branch = value.branches.get(i);
            line(prefix + "case" + (i + 1) + ":");
            assign(branch.value);
            command("jmp " + end);
        }

        Branch defaultBranch = value.branches.get(defaultIndex);
        line(other + ":");
        assign(defaultBranch.value);
        line(end + ":");
    }

    void compare(String key, Range range, String target, boolean last, String other) {
        command("cmp " + key + ", " + range.from);
        if (range.from == range.to) {
            command("je " + target);
            return;
        }

        rangeNumber++;
        String next = "after_range" + rangeNumber;
        if (last) {
            next = other;
        }
        command("jl " + next);
        command("cmp " + key + ", " + range.to);
        command("jle " + target);
        if (!last) {
            line(next + ":");
        }
    }
}
