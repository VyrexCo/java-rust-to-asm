package ru.kochedykovdev.translator;

class AsmMath {
    AsmGenerator asm;
    String result;
    String second;

    AsmMath(AsmGenerator asm) {
        this.asm = asm;
    }

    void calculate(Expression value) {
        if (value.numberType.type.equals("i64")) {
            result = "rax";
            second = "rcx";
        } else {
            result = "eax";
            second = "ecx";
        }
        write(value.formula);
    }

    String operand(Token word) {
        if (word.type.equals("id")) return "[v_" + word.text + "]";
        return String.valueOf(word.value);
    }

    void write(Token word) {
        if (word.isValue()) {
            asm.command("mov " + result + ", " + operand(word));
            return;
        }
        write(word.left);
        String sign = word.type;
        Token right = word.right;
        if (sign.equals("-") && right.startsWithMinus()) {
            sign = "+";
            right = right.right;
        }

        if (right.isValue()) {
            String numberOrName = operand(right);
            operation(sign, numberOrName);
            return;
        }
        asm.command("push rax");
        write(right);
        asm.command("mov " + second + ", " + result);
        asm.command("pop rax");
        operation(sign, second);
    }

    void operation(String sign, String operand) {
        if (sign.equals("+")) {
            asm.command("add " + result + ", " + operand);
        } else if (sign.equals("-")) {
            asm.command("sub " + result + ", " + operand);
        } else if (sign.equals("*")) {
            asm.command("imul " + result + ", " + operand);
        } else if (sign.equals("/")) {
            if (!operand.equals(second)) {
                asm.command("mov " + second + ", " + operand);
            }
            if (result.equals("rax")) asm.command("cqo");
            else asm.command("cdq");
            asm.command("idiv " + second);
        }
    }
}
