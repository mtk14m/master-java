package code;

import code.exercices.chap01.Calculator;
import code.exercices.chap01.LoopManager;

class ModernJava{
    public static void main(String[] args) {
        
        exercice01();
    }
    //exercices
    public static void exercice01(){
        //calculator
        Calculator calculator = new Calculator();

        System.out.println("Calculator");
        System.out.println("10 + 5 = " + calculator.calculate(10, 5, "+"));
        System.out.println("10 - 5 = " + calculator.calculate(10, 5, "-"));
        System.out.println("10 * 5 = " + calculator.calculate(10, 5, "*"));
        System.out.println("10 / 5 = " + calculator.calculate(10, 5, "/"));
        System.out.println("10 % 5 = " + calculator.calculate(10, 5, "%"));

        //LoopManager
        System.out.println("Loop Manager");
        LoopManager loopManager = new LoopManager();
        loopManager.findPrimeNumbers(10);
        System.out.println("10! = " + loopManager.factorial(10));
        System.out.println("5! = " + loopManager.factorial(5));
        System.out.println("1! = " + loopManager.factorial(1));

        System.out.println("Loop game");
        loopManager.randomGuess();

    }
}
