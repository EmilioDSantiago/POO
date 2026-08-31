public class Ejercicios_bloque1 {


    /**
     * 
     * This excersise will return a sintax error, this beacuse f1 is not being initialized (is only being declared but has no value)
     */
    public void ejercicio1_bloque1(){

        // double f1, f2 = 3.5f, f3 = 4;
        // double f4 = f1 * f2;

        //My proposed solution

        double f1 = 2.0f; // assing a value to f1
        double f2 = 3.5f; 
        double f3 = 4;
        double f4 = f1 * f2; 

        System.out.println("f1 = " + f1);
        System.out.println("f2 = " + f2);
        System.out.println("f3 = " + f3);
        System.out.println("f4 = " + f4);
    }

    /**
     * This excersise is about the declaration of variables
     */
    public void ejercicio2_bloque1(){

        /**
         * 
         * float f = 3.5; //Inorrect, needs f at the end to tell compiler is float, this will be double as defect
         * int i = -6200_000_34; //Correct, compiler will ignore underscores
         * byte b = 135 //Incorrect, this because byte could only store values between [-128, 127], so 135 is out of range.
         * long l = 4_567_890_000 //Incorrect, compiler will ignore underscores but l is seen as a int data type, so is missing "L" at the end. 4_56..._000L
         * short s = 094; //Incorrect, prefix "0" indicates is octal notation, but in octal there is no 9.
         * double d = 1E-100; //Correct compiler supports this notation
         * char c = 2500;//Correct, char can store 2 byte size values.
         * boolean b = True;//Incorrect true must be lowercase.
         * 
         */

        // Valid declarations
        float f = 3.5f;
        int i = -6200_000_34;
        long l = 4_567_890_000L;
        double d = 1E-100;
        char c = 2500;
        boolean b = true;

        System.out.println("float f = " + f);
        System.out.println("int i = " + i);
        System.out.println("long l = " + l);
        System.out.println("double d = " + d);
        System.out.println("char c = " + c);
        System.out.println("boolean b = " + b);
    }

    /**
     * This excersise is about data types hierarchy and promotion
    */
    public void ejercicio3_bloque1(){

        /**
         * i = int
         * f = float
         * l = long
         * type x = (i * f) / 2 - l;
         * 
         * The expression above will follow these steps:
         *  1. (i * f) = when a operation occurs between these two data types, int converts into float. = float
         *  2. f / 2 = the number two 2 (int) will convert into float to make the operation. = float
         *  3. f - l = here float has the highest hierarchy, so long will promote to = float
         *  
         * So x can be float or double.
         * 
         */
            int i = 10;
            float f = 3.5f; 
            long l = 2;

            float x = (i * f) / 2 - l;
            System.out.println("x = " + x);
    }

    public void ejercicio4_bloque1(){

        String s1 = new String("Hola");

        //This is the correct way,java executes methods from left to right, first we convert s1 string into upper case and then we extract the 3 index element (index starts from zero)
        // also the method chartAt, returns a char, so c data type needs to be char.
        char c = s1.toUpperCase().charAt(3);
        System.out.println("Character = " + c);
    }
    
}
