/**
 * Executes basic four-function integer arithmetic (+, -, *, /) and intercepts
 * ArithmeticException triggered by zero-denominator division.
 */

package Ejercicios_tarea2;

    /**
     * Default constructor for class instantiation.
     */
public class T2E8_Calculator {

    public T2E8_Calculator(){

    }

    /**
     * Computes arithmetic addition of two integer operands.
     *
     * @param a Left operand.
     * @param b Right operand.
     * @return Sum of operands.
     */
    private int Sum(int a, int b){
        return a + b;
    }

    /**
     * Computes arithmetic subtraction of two integer operands.
     *
     * @param a Left operand.
     * @param b Right operand.
     * @return Difference of operands.
     */
    private int Subtraction(int a, int b){
        return a - b;
    }

    /**
     * Computes arithmetic product of two integer operands.
     *
     * @param a Multiplicand.
     * @param b Multiplier.
     * @return Product of operands.
     */
    private int Multiply(int a, int b){
        return a * b;
    }

    /**
     * Executes integer division, propagating runtime exception on zero denominator.
     *
     * @param a Dividend.
     * @param b Divisor.
     * @return Quotient of integer division.
     * @throws ArithmeticException If divisor equals zero.
     */
    private int Division(int a, int b){
        return a/b;
    }
    
    /**
     * Dispatches arithmetic execution based on operator token and catches division faults.
     *
     * @param operand Mathematical operator character (+, -, *, /).
     * @param a First integer operand.
     * @param b Second integer operand.
     * @return Calculated operation scalar, or -1 on caught arithmetic fault/invalid token.
     * The original statement specified double data types operands. I read that Jva does not throw aritmetic exprssions, so when there is a
     * invalid operation like division by zero it returns NAN.
     *  */ 

    public int Calculate(char operand, int a, int b){

        switch (operand) {
            case '+':
                return Sum(a, b);

            case '-':
                return Subtraction(a, b);

            case '*':
                return Multiply(a, b);

            case '/':
                try {
                    return Division(a, b);
                } catch (ArithmeticException e) {
                    System.out.println("The calculator does not supoort division by zero or zero");
                    return -1;
                    
                }

            default:
                System.out.println("The calculator does not supoort the operation submitted!");
                return -1;
        }
    }
}
