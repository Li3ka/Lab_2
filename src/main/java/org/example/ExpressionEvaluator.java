package org.example;

import java.util.*;
import java.util.function.Function;


/**
 * Класс для вычисления арифметических выражений с поддержкой:
 *   Чисел (целых и вещественных)
 *   Операторов: +, -, *, /
 *   Скобок: ( )
 *   Переменных (например, x, y)
 *   Функций: sin, cos, sqrt, abs
 * Выражение должно быть записано с пробелами между токенами.
 * Пример: sqrt ( x ) + 2 * y
 *
 */
public class ExpressionEvaluator {
    /**
     * Карта предопределённых математических функций.
     * Ключ — имя функции (например, "sin"), значение — функция-обработчик.
     */
    private static final Map<String, Function<Double, Double>> FUNCTIONS = new HashMap<>();
    static {
        FUNCTIONS.put("sin", Math::sin);
        FUNCTIONS.put("cos", Math::cos);
        FUNCTIONS.put("sqrt", Math::sqrt);
        FUNCTIONS.put("abs", Math::abs);
    }
    /**
     * Точка входа в программу.
     * <p>
     * Запрашивает у пользователя арифметическое выражение,
     * автоматически извлекает все переменные,
     * запрашивает их значения и вычисляет результат.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите выражение: ");
        String expression = scanner.nextLine();

        try {
            Set<String> variables = extractVariables(expression);
            Map<String, Double> varValues = new HashMap<>();

            for (String var : variables) {
                System.out.print("Введите значение для переменной '" + var + "': ");
                varValues.put(var, scanner.nextDouble());
            }

            double result = evaluate(expression, varValues);
            System.out.println("Результат: " + result);
        } catch (Exception e) {
            System.err.println("Ошибка в выражении: " + e.getMessage());
        }
    }
    /**
     * Извлекает имена переменных из выражения.
     * Игнорирует числа, операторы, скобки и имена встроенных функций.
     * Распознаёт только корректные идентификаторы (начинаются с буквы, далее буквы/цифры/подчёркивания).
     *
     * @param expression входное выражение с пробелами между токенами
     * @return множество уникальных имён переменных
     */
    private static Set<String> extractVariables(String expression) {
        Set<String> tokens = new LinkedHashSet<>(Arrays.asList(expression.split("\\s+")));
        Set<String> vars = new LinkedHashSet<>();
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            if (isNumeric(token) || isOperator(token) || "(".equals(token) || ")".equals(token)) {
                continue;
            }
            if (FUNCTIONS.containsKey(token)) {
                continue;
            }
            if (token.matches("[a-zA-Z][a-zA-Z0-9_]*")) {
                vars.add(token);
            } else {
                // Неизвестный токен — будет ошибка позже
            }
        }
        return vars;
    }
    /**
     * Вычисляет значение выражения с учётом заданных значений переменных
     * @param expression выражение в инфиксной нотации с пробелами
     * @param variables  карта значений переменных (имя → значение)
     * @return численный результат вычисления
     * @throws Exception если выражение некорректно (синтаксис, деление на ноль и т.д.)
     */
    public static double evaluate(String expression, Map<String, Double> variables) throws Exception {
        String postfix = infixToPostfix(expression, variables.keySet());
        return evaluatePostfix(postfix, variables);
    }
    /**
     * Преобразует инфиксное выражение в постфиксное (обратную польскую запись)
     * с учётом переменных и функций.
     * @param expression      инфиксное выражение с пробелами между токенами
     * @param variableNames   множество имён переменных, используемых в выражении
     * @return постфиксное выражение в виде строки с пробелами
     * @throws Exception при синтаксических ошибках (несбалансированные скобки, неизвестные токены)
     */
    public static String infixToPostfix(String expression, Set<String> variableNames) throws Exception {
        String[] tokens = expression.split("\\s+");
        Stack<String> operatorStack = new Stack<>();
        StringBuilder postfix = new StringBuilder();

        for (String token : tokens) {
            if (token.isEmpty()) continue;

            if (isNumeric(token)) {
                postfix.append(token).append(" ");
            } else if (variableNames.contains(token)) {
                postfix.append(token).append(" ");
            } else if (FUNCTIONS.containsKey(token)) {
                operatorStack.push(token);
            } else if (isOperator(token)) {
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")
                        && precedence(operatorStack.peek()) >= precedence(token)) {
                    postfix.append(operatorStack.pop()).append(" ");
                }
                operatorStack.push(token);
            } else if (token.equals("(")) {
                operatorStack.push(token);
            } else if (token.equals(")")) {
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    postfix.append(operatorStack.pop()).append(" ");
                }
                if (operatorStack.isEmpty()) {
                    throw new Exception("Неправильное количество скобок");
                }
                operatorStack.pop(); // удаляем '('
                if (!operatorStack.isEmpty() && FUNCTIONS.containsKey(operatorStack.peek())) {
                    postfix.append(operatorStack.pop()).append(" ");
                }
            } else {
                throw new Exception("Неизвестный токен: " + token);
            }
        }

        while (!operatorStack.isEmpty()) {
            String op = operatorStack.pop();
            if ("(".equals(op) || ")".equals(op)) {
                throw new Exception("Неправильное количество скобок");
            }
            postfix.append(op).append(" ");
        }

        return postfix.toString().trim();
    }
    /**
     * Вычисляет значение постфиксного выражения с использованием стека.
     * @param postfix    постфиксное выражение с пробелами между токенами
     * @param variables  карта значений переменных
     * @return результат вычисления
     * @throws Exception при ошибках: недостаток операндов, деление на ноль, неизвестные токены
     */
    public static double evaluatePostfix(String postfix, Map<String, Double> variables) throws Exception {
        Stack<Double> stack = new Stack<>();
        String[] tokens = postfix.split("\\s+");

        for (String token : tokens) {
            if (token.isEmpty()) continue;

            if (isNumeric(token)) {
                stack.push(Double.parseDouble(token));
            } else if (variables.containsKey(token)) {
                stack.push(variables.get(token));
            } else if (FUNCTIONS.containsKey(token)) {
                if (stack.isEmpty()) {
                    throw new Exception("Недостаточно операндов для функции: " + token);
                }
                double arg = stack.pop();
                stack.push(FUNCTIONS.get(token).apply(arg));
            } else if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new Exception("Недостаточно операндов для операции: " + token);
                }
                double b = stack.pop();
                double a = stack.pop();
                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/":
                        if (b == 0) throw new Exception("Деление на ноль");
                        stack.push(a / b);
                        break;
                    default: throw new Exception("Неизвестный оператор: " + token);
                }
            } else {
                throw new Exception("Неизвестный токен в постфиксной записи: " + token);
            }
        }

        if (stack.size() != 1) {
            throw new Exception("Ошибка: неверное количество операндов");
        }
        return stack.pop();
    }
    /**
     * Проверяет, представляет ли строка допустимое число.
     *
     * @param str строка для проверки
     * @return true, если строка — число (целое или вещественное); иначе false
     */
    public static boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return false;
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    /**
     * Проверяет, является ли строка арифметическим оператором.
     *
     * @param str строка для проверки
     * @return true}, если строка — один из операторов:  +,  -, *, /;
     *         иначе false}
     */
    public static boolean isOperator(String str) {
        return "+".equals(str) || "-".equals(str) || "*".equals(str) || "/".equals(str);
    }
    /**
     * Возвращает приоритет оператора для учёта порядка операций.
     *
     * @param op строка-оператор
     * @return приоритет: 2 для *},/}; 1 для +}, -}; 0 для неоператоров
     */
    public static int precedence(String op) {
        if ("+".equals(op) || "-".equals(op)) return 1;
        if ("*".equals(op) || "/".equals(op)) return 2;
        return 0;
    }
}