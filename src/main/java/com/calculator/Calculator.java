package com.calculator;

public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public boolean isPositive(int number) {
        return number > 0;
    }

    public static void main(String[] args) {

        Calculator calc = new Calculator();

        System.out.println("--- Jenkins Automatic Build Testing ---");

        System.out.println("Addition (5 + 3): " + calc.add(5, 3));

        System.out.println("Subtraction (5 - 3): " + calc.subtract(5, 3));
    }
}