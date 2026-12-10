package com.cocoonsilk.phase1;

import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 1 - "Applying stack for simple expression handling (basic level)".
 *
 * Used as the marketplace BILL CALCULATOR, e.g.  "25 * 680 + 150"  (qty x price + transport).
 *
 * Steps (all done with our own LinkedStack):
 *   1. Check brackets are balanced          -> stack of brackets
 *   2. Convert infix to postfix             -> operator stack  (Shunting-yard)
 *   3. Evaluate the postfix expression      -> operand stack
 */
public class ExpressionEvaluator {

    /** Everything the UI shows for one evaluation. */
    public static class Result {
        public final List<String> tokens;
        public final List<String> postfix;
        public final double value;

        Result(List<String> tokens, List<String> postfix, double value) {
            this.tokens = tokens;
            this.postfix = postfix;
            this.value = value;
        }
    }

    public static Result evaluate(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Expression is empty");
        }
        if (!isBalanced(expression)) {
            throw new IllegalArgumentException("Brackets are not balanced");
        }
        List<String> tokens = tokenize(expression);
        List<String> postfix = toPostfix(tokens);
        double value = evaluatePostfix(postfix);
        return new Result(tokens, postfix, value);
    }

    /** Step 1: bracket matching with a stack. */
    public static boolean isBalanced(String expr) {
        LinkedStack<Character> stack = new LinkedStack<>();
        for (char c : expr.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                if (stack.isEmpty()) return false;
                char open = stack.pop();
                if ((c == ')' && open != '(') || (c == ']' && open != '[') || (c == '}' && open != '{')) {
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }

    /** Splits "25*680+(150)" into [25, *, 680, +, (, 150, )]. [] and {} are treated as (). */
    public static List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }

            if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) i++;
                tokens.add(expr.substring(start, i));
                continue;
            }
            if (c == '[' || c == '{') c = '(';
            if (c == ']' || c == '}') c = ')';

            if ("+-*/()".indexOf(c) >= 0) {
                boolean unary = c == '-' && (tokens.isEmpty() || isOperator(last(tokens)) || last(tokens).equals("("));
                if (unary) {
                    int j = i + 1;
                    while (j < expr.length() && Character.isWhitespace(expr.charAt(j))) j++;
                    if (j < expr.length() && (Character.isDigit(expr.charAt(j)) || expr.charAt(j) == '.')) {
                        // negative number literal, e.g. "3 * -4" -> token "-4"
                        int start = j;
                        while (j < expr.length() && (Character.isDigit(expr.charAt(j)) || expr.charAt(j) == '.')) j++;
                        tokens.add("-" + expr.substring(start, j));
                        i = j;
                        continue;
                    }
                    if (tokens.isEmpty() || last(tokens).equals("(")) {
                        tokens.add("0");          // "-(2+3)" -> "0 - (2+3)"
                    } else {
                        throw new IllegalArgumentException("Invalid use of '-' after an operator");
                    }
                }
                tokens.add(String.valueOf(c));
                i++;
                continue;
            }
            throw new IllegalArgumentException("Invalid character '" + c + "' - use numbers and + - * / ( )");
        }
        return tokens;
    }

    /** Step 2: infix -> postfix using an operator stack. */
    public static List<String> toPostfix(List<String> tokens) {
        List<String> output = new ArrayList<>();
        LinkedStack<String> ops = new LinkedStack<>();

        for (String t : tokens) {
            if (isNumber(t)) {
                output.add(t);
            } else if (t.equals("(")) {
                ops.push(t);
            } else if (t.equals(")")) {
                while (!ops.isEmpty() && !ops.peek().equals("(")) output.add(ops.pop());
                ops.pop(); // discard "("
            } else { // operator
                while (!ops.isEmpty() && isOperator(ops.peek())
                        && precedence(ops.peek()) >= precedence(t)) {
                    output.add(ops.pop());
                }
                ops.push(t);
            }
        }
        while (!ops.isEmpty()) output.add(ops.pop());
        return output;
    }

    /** Step 3: evaluate postfix using an operand stack. */
    public static double evaluatePostfix(List<String> postfix) {
        LinkedStack<Double> stack = new LinkedStack<>();
        for (String t : postfix) {
            if (isNumber(t)) {
                stack.push(Double.parseDouble(t));
            } else {
                if (stack.size() < 2) throw new IllegalArgumentException("Expression is incomplete near '" + t + "'");
                double b = stack.pop();
                double a = stack.pop();
                switch (t) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/":
                        if (b == 0) throw new IllegalArgumentException("Division by zero");
                        stack.push(a / b);
                        break;
                    default: throw new IllegalArgumentException("Unknown operator " + t);
                }
            }
        }
        if (stack.size() != 1) throw new IllegalArgumentException("Expression is not valid");
        return stack.pop();
    }

    private static boolean isOperator(String t) {
        return t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/");
    }

    private static boolean isNumber(String t) {
        if (t.equals(".")) throw new IllegalArgumentException("'.' is not a number");
        char first = t.length() > 1 && t.charAt(0) == '-' ? t.charAt(1) : t.charAt(0);
        return Character.isDigit(first) || first == '.';
    }

    private static int precedence(String op) {
        return (op.equals("*") || op.equals("/")) ? 2 : 1;
    }

    private static String last(List<String> list) {
        return list.get(list.size() - 1);
    }
}
