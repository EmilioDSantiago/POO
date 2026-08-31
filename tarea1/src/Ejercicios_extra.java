import java.util.InputMismatchException;
import java.util.Scanner;

public class Ejercicios_extra {
    


    public void ejercicio1_extra(){
        System.out.println(! (3>2) || 10==2); 
        /**
         * The expression above follows the next steps:
         * 1. 3>2 is true, so ! (3>2) is false
         * 2. 10==2 is false
         * 3. false || false is false
         */
    }


    public void ejercicio2_extra(){
        String name = "Emilio"; // 
        System.out.println( name.length()); //Here it will print the length of the string, which is 6
        System.out.println( name.charAt(1))     ; //Here will print the character at index 1, which is "m", the method charSt returns a char not a string.
        System.out.println( name.charAt(name.length()-2)); // Here will print the character at index 4, which is "i".
        System.out.println( name.substring(0,2)); //Here will print the substring from index 0 to index 2, which is "Em"
    }


    public void ejercicio3_extra(){
        String x = "iteso"; //esta en el string pool
        String y = "iteso"; //esta en el string pool
        String z1 = new String("iteso"); // se crea en heap de memoria
        String z2 = new String("iteso"); // se crea en heap memoria
        System.out.println("x == y ? " + (x ==y)); // returns true because both x and y point to the same string in the string pool
        System.out.println("z1 == z2 ? " + (z1 == z2)); // returns false because z1 and z2 are different objects in the heap
        System.out.println("x == z1 ? " + (x ==z1)); // returns false because x is in the string pool and z1 is in the heap
        System.out.println("x.equals(z1) ? " + (x.equals(z1))); // returns true because the content of both strings is the same
    }

    public void ejercicio4_extra(){
        // public class ForTesting{
        //     public static void main(String[} args){
        //         for(int i=0; i < 10; i++){
        //             for(int j =0; j < 10; j++){           
        //                  System.out.println(" i, j = " + "i"+ " " + "j");

        /**
         * Proposed solution:
         * */
        
        int sum = 0;

        for (int i = 0; i < 10; i++) {

            for (int j = 0; j < 10; j++) {

                sum = i + j;

                // We check if the sum is even and different from 2

                if (sum % 2 == 0 && sum != 2) {

                    System.out.println(sum + " " + i + " " + j);
                }
            }
        }
    }


    public void ejercicio5_extra(){
        /**
         * In this excerscise the exception is caused by the user input, if the user inputs a string instead of an integer, the program will throw an InputMismatchException. 
         * The try-catch block is used to handle this exception and print an error message to the user. 
         * The finally block is used to execute code that should run regardless of whether an exception was thrown or not.
         */
        Scanner in = new Scanner(System.in);
        System.out.println("Dame un número");
        try{
        int num = in.nextInt();
        }catch( InputMismatchException error){
        System.out.println("Error. Solo números son válidos");
        error.printStackTrace();
        } finally{
        System.out.println("Im here");
        }
        System.out.println("Keep learning!!");

      }
}

