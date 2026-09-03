/**
 * Maps numeric representations of weekdays [1, 7] to their textual names
 * using branch selection via switch statement.
 */
package Ejercicios_tarea2;

/**
     * Default constructor for class instantiation.
     */
public class T2E7_SwitchCase {

    public T2E7_SwitchCase(){

    }

    /**
     * Evaluates integer input against valid calendar weekdays where 1 maps to Monday,
     * printing mapped label or boundary error to stdout.
     *
     * @param day Numeric calendar day index to decode.
     */
    public void get_DayWeek(int day){
        switch (day) {
            case 1:
                System.out.println("Monday");
                break;
            case 2:
                System.out.println("Tuesday");
                break;
            case 3:
                System.out.println("Wednesday");
                break;
            case 4:
                System.out.println("Thursday");
                break;
            case 5:
                System.out.println("Friday");
                break;
            case 6:
                System.out.println("Saturday");
                
                break;
            case 7:
                System.out.println("Sunday");
                break;
            default:
                System.out.println("Day out of range!");
                break;
        }
    }
}
