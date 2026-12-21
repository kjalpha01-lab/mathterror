package com.mathterror;

import java.util.Random;

/** Gera perguntas de 4 níveis. Toda resposta é um número inteiro. */
public final class MathQuestions {
    /** tier: 0 = fácil, 1 = médio, 2 = difícil, 3 = insano */
    public record Question(String text, int answer, int tier) {}

    private static final Random R = new Random();

    private MathQuestions() {}

    private static int r(int min, int max) {
        return min + R.nextInt(max - min + 1);
    }

    private static Question q(String text, int answer) {
        return new Question(text, answer, 0);
    }

    /** Quanto maior a sequência de acertos, menos perguntas fáceis aparecem. */
    public static Question generate(int streak) {
        int minTier = Math.min(2, streak / 3);
        int tier = minTier + R.nextInt(4 - minTier);
        Question raw = switch (tier) {
            case 0 -> easy();
            case 1 -> medium();
            case 2 -> hard();
            default -> extreme();
        };
        return new Question(raw.text(), raw.answer(), tier);
    }

    // Nível 0: fácil
    private static Question easy() {
        int t = R.nextInt(4);
        if (t == 0) {
            int a = r(1, 30), b = r(1, 30);
            return q(a + " + " + b + " = ?", a + b);
        }
        if (t == 1) {
            int a = r(10, 40), b = r(1, a);
            return q(a + " - " + b + " = ?", a - b);
        }
        if (t == 2) {
            int a = r(2, 5), b = r(2, 9);
            return q(a + " × " + b + " = ?", a * b);
        }
        int n = 2 * r(1, 25);
        return q("Metade de " + n + " = ?", n / 2);
    }

    // Nível 1: médio
    private static Question medium() {
        int t = R.nextInt(5);
        if (t == 0) {
            int a = r(2, 12), b = r(2, 12);
            return q(a + " × " + b + " = ?", a * b);
        }
        if (t == 1) {
            int b = r(2, 12), res = r(2, 12);
            return q((b * res) + " ÷ " + b + " = ?", res);
        }
        if (t == 2) {
            int a = r(10, 99), b = r(10, 99);
            return q(a + " + " + b + " = ?", a + b);
        }
        if (t == 3) {
            int a = r(50, 99), b = r(10, a);
            return q(a + " - " + b + " = ?", a - b);
        }
        int a = r(1, 20), d = r(2, 9);
        return q(a + ", " + (a + d) + ", " + (a + 2 * d) + ", ?", a + 3 * d);
    }

    // Nível 2: difícil
    private static Question hard() {
        int t = R.nextInt(7);
        if (t == 0) {
            int a = r(11, 25), b = r(3, 9);
            return q(a + " × " + b + " = ?", a * b);
        }
        if (t == 1) {
            int a = r(100, 999), b = r(100, 999);
            return R.nextBoolean()
                    ? q(a + " + " + b + " = ?", a + b)
                    : q(Math.max(a, b) + " - " + Math.min(a, b) + " = ?", Math.max(a, b) - Math.min(a, b));
        }
        if (t == 2) {
            int a = r(10, 50), b = r(2, 9), c = r(2, 9);
            return q(a + " + " + b + " × " + c + " = ?", a + b * c);
        }
        if (t == 3) {
            int a = r(2, 20), b = r(2, 20), c = r(2, 9);
            return q("(" + a + " + " + b + ") × " + c + " = ?", (a + b) * c);
        }
        if (t == 4) {
            int a = r(20, 99), b = r(3, 9);
            return q("Resto de " + a + " ÷ " + b + " = ?", a % b);
        }
        if (t == 5) {
            int a = r(1, 5), ratio = r(2, 4);
            return q(a + ", " + (a * ratio) + ", " + (a * ratio * ratio) + ", ?", a * ratio * ratio * ratio);
        }
        int[] pcts = {10, 20, 25, 50, 75};
        int p = pcts[R.nextInt(pcts.length)];
        int y = 20 * r(1, 20);
        return q(p + "% de " + y + " = ?", p * y / 100);
    }

    // Nível 3: insano
    private static Question extreme() {
        int t = R.nextInt(6);
        if (t == 0) {
            int a = r(12, 35), b = r(11, 19);
            return q(a + " × " + b + " = ?", a * b);
        }
        if (t == 1) {
            int a = r(13, 25);
            return q(a + "² = ?", a * a);
        }
        if (t == 2) {
            int n = r(4, 20);
            return q("√" + (n * n) + " = ?", n);
        }
        if (t == 3) {
            int a = r(2, 9), x = r(2, 15), b = r(1, 30);
            return q(a + "x + " + b + " = " + (a * x + b) + ",  x = ?", x);
        }
        if (t == 4) {
            int a = r(2, 9), b = r(2, 9), c = r(2, 9), d = r(2, 9);
            return q(a + " × " + b + " - " + c + " × " + d + " = ?", a * b - c * d);
        }
        int n = r(5, 12);
        return q("2^" + n + " = ?", 1 << n);
    }
}
