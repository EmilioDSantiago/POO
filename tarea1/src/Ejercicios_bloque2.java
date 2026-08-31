public class Ejercicios_bloque2 {
    

    public void ejercicio1_bloque2(){

        int a = (10*2)-5; //a value is equal to 15

        float x = a/2.5f; //x value is equal to 6.0

        int y = 15%4; // y  value is equal to the residue 3

        double d = a/2; // d value is equal to 7.0, this because the operation occurs between integrers

        String s = "hola" + "mundo"; // S concats the two strings, so s is equal to "hola mundo"

        s = "Yo tengo" + a + "años"; //S concats all values assinged, so it will be equal to "Yo tengo 15 años"

        s = "en 20 años tendre" + (a + 20); // "En 20 años tendré 35"

        s = "En 20 años tendré" + a + 20; //"En 20 años tendré 1520"

        s = a + 20 + "años tendré 20"; //"35 años tendre en 20" //java executes from lef to right, so the first operation is a + 20 = 35, then it concats with the string.


        System.out.println("a = " + a);
        System.out.println("x = " + x);
        System.out.println("y = " + y);
        System.out.println("d = " + d);

        System.out.println("String 1 = " + ("hola" + "mundo"));
        System.out.println("String 2 = " + ("Yo tengo " + a + " años"));
        System.out.println("String 3 = " + ("En 20 años tendré " + (a + 20)));
        System.out.println("String 4 = " + ("En 20 años tendré " + a + 20));
        System.out.println("String 5 = " + (a + 20 + " años tendré 20"));

        int x2 = 40;
        int y2 = 120;

        /**
         * x >= 40; -> true
         * y != 3 * x; -> false
         */

        boolean b1 = false;
        boolean b2 = true;
        /**
         * !b1 && b2 || b1
         * 1. true && true = true
         * 2. true || false = true
         * true
         */

        boolean result1 = !b1 && b2 || b1;

        System.out.println("Result 1 = " + result1);

        a = 30;
        int b = 60;
        /**
         * b < a || b > 2 * a
         * 
         * 1. 2 * 30 = 60; 
         * 2. 60 < 30; -> false
         * 3. 60 > 60; -> false
         * 4. false || false; -> false
         * false
         */

        boolean result2 = b < a || b > 2 * a;

        System.out.println("Result 2 = " + result2);
    }
}
