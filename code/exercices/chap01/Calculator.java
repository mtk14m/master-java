package code.exercices.chap01;

public class Calculator {
    
    private int add(int a, int b){
        return a + b; 
    }

    private int sub(int a, int b){
        return a - b;
    }

    private int multiply(int a, int b ){
        return a * b;
    }

    private int divide(int a, int b){
        if ( b == 0){
            throw new ArithmeticException("Divide by zero");
        }
        return a / b;
    }

    private int modulo(int a, int b){
        return a % b;
    }


    /**
     * @param a
     * @param b
     * @param operation
     * @return resultat du calcule
     */
    public int calculate(int a, int b, String operation) throws ArithmeticException {

        return switch(operation){
            case "+" -> add(a, b);
            case "-" -> sub(a, b);
            case "*" -> multiply(a, b);
            case "/" -> divide(a, b);
            case "%" -> modulo(a, b);
            default -> throw new ArithmeticException("Invalid operation: " + operation);
        };
    }

}
