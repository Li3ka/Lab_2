package org.example;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExpressionEvaluatorTest {

    @Test
    void testSimpleAddition() throws Exception {
        Map<String, Double> vars = new HashMap<>();
        assertEquals(5.0, ExpressionEvaluator.evaluate("2 + 3", vars), 0.001);
    }

    @Test
    void testWithVariable() throws Exception {
        Map<String, Double> vars = new HashMap<>();
        vars.put("x", 10.0);
        assertEquals(15.0, ExpressionEvaluator.evaluate("x + 5", vars), 0.001);
    }

    @Test
    void testSqrtFunction() throws Exception {
        Map<String, Double> vars = new HashMap<>();
        vars.put("a", 16.0);
        assertEquals(4.0, ExpressionEvaluator.evaluate("sqrt ( a )", vars), 0.001);
    }

    @Test
    void testDivisionByZero() {
        Map<String, Double> vars = new HashMap<>();
        Exception exception = assertThrows(Exception.class, () ->
                ExpressionEvaluator.evaluate("1 / 0", vars)
        );
        assertTrue(exception.getMessage().contains("Деление на ноль"));
    }

    @Test
    void testMismatchedParentheses() {
        Map<String, Double> vars = new HashMap<>();
        Exception exception = assertThrows(Exception.class, () ->
                ExpressionEvaluator.evaluate("( 2 + 3", vars)
        );
        assertTrue(exception.getMessage().contains("Неправильное количество скобок"));
    }
}
