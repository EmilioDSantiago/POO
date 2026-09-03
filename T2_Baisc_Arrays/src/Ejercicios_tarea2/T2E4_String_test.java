package Ejercicios_tarea2;
public class T2E4_String_test {

    public T2E4_String_test(){

        int a = 4;
        int x = 10;
        System.out.println("Valor de --a = " + --a); //This will print 3 because there is a -- prefix
        System.out.println("Valor de a++ = " + a++); //This will print 3 because a was previously decremented to 3 and the ++ is a postfix so it will print the value of a before incrementing it to 4
        System.out.println("Valor de x = " + (x>>2)); // This will print 2 because the paretnthesis has more priority ahd the result is concatenating with the string
        System.out.println("Valor de x+a++ = " + (x+a++)); //This will print a 14, although there is a post increment of a, that will execute at the end
    }
}
