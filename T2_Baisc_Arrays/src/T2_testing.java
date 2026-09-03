/**
 * This is the main app file for testing all homework excercises from Ejercicios_tarea2 package, which includes one class for each 
 * excercise. 
 * Here all clases will be initializated. But they are commented, so the terminal does not collapse with too much infomration printed.
 * Each class has its comments accordingly 
 */

import Ejercicios_tarea2.*;

public class T2_testing {
    public static void main(String[] args) throws Exception {
        
        //E1
        // T2E1_String_comparasion E1test = new T2E1_String_comparasion();
        // E1test.Strings();

        //E2
        // String rawStr = "A man a plan a canal Panama";
        // T2E2_Palindrome e2 = new T2E2_Palindrome(rawStr);
        // e2.isPalindrome();

        // String str2 = "   a   ";
        // T2E2_Palindrome t2 = new T2E2_Palindrome(str2);
        // t2.isPalindrome();

        // String str3 = "abccbaX";
        // T2E2_Palindrome t3 = new T2E2_Palindrome(str3);
        // t3.isPalindrome();

        //E3
        // String phrase1 = "java es genial y aprender java es util";
        // String target1 = "java";
        // T2E3_String_Split t1 = new T2E3_String_Split(phrase1);
        // t1.splitPhrase(target1);

        // String phrase2 = "sistemas embebidos y arquitectura de computadoras";
        // String target2 = "microcontrolador";
        // T2E3_String_Split t2 = new T2E3_String_Split(phrase2);
        // t2.splitPhrase(target2);

        // String phrase3 = "test data test stream test";
        // String target3 = "test";
        // T2E3_String_Split t3 = new T2E3_String_Split(phrase3);
        // t3.splitPhrase(target3);

        //E4
        // T2E4_String_test E4test = new T2E4_String_test();
        
        //E5
        // System.out.println("--- Test 1 (3x2) ---");
        // T2E5_Matrix m1 = new T2E5_Matrix(3, 2);
        // m1.printMatrix();
        // m1.sumMatrix_row();
        // m1.total_sum_Matrix();

        // System.out.println("--- Test 2 (1x4) ---");
        // T2E5_Matrix m2 = new T2E5_Matrix(1, 4);
        // m2.printMatrix();
        // m2.sumMatrix_row();
        // m2.total_sum_Matrix();

        // System.out.println("--- Test 3 (1x1) ---");
        // T2E5_Matrix m3 = new T2E5_Matrix(1, 1);
        // m3.printMatrix();
        // m3.sumMatrix_row();
        // m3.total_sum_Matrix();

        //E6
        // T2E6_TryCatch t1 = new T2E6_TryCatch(5);
        // int val1 = t1.getValue(t1.array, 5);
        // System.out.println("Returned value: " + val1);

        // T2E6_TryCatch t2 = new T2E6_TryCatch(5);
        // int val2 = t2.getValue(t2.array, -1);
        // System.out.println("Returned value: " + val2);

        // T2E6_TryCatch t3 = new T2E6_TryCatch(5);
        // int val3 = t3.getValue(t3.array, 4);
        // System.out.println("Returned value: " + val3);

        //E7
        // T2E7_SwitchCase e7 = new T2E7_SwitchCase();
        // e7.get_DayWeek(1);
        // e7.get_DayWeek(8);
        // e7.get_DayWeek(0);

        //E8
        // T2E8_Calculator calc = new T2E8_Calculator();

        // int res1 = calc.Calculate('/', 10, 0);
        // System.out.println("Result: " + res1);

        // int res2 = calc.Calculate('*', 6, 7);
        // System.out.println("Result: " + res2);

        // int res3 = calc.Calculate('%', 10, 2);
        // System.out.println("Result: " + res3);

        //E9
        // int[] arr1 = {1, 3, 5, 7, 8};
        // T2E9_Array t1 = new T2E9_Array(arr1);
        // t1.LocateNumbers(12);

        // int[] arr2 = {2, 4, 6, 8};
        // T2E9_Array t2 = new T2E9_Array(arr2);
        // t2.LocateNumbers(15);

        // int[] arr3 = {14, -3, 0, 8, 5};
        // T2E9_Array t3 = new T2E9_Array(arr3);
        // t3.LocateNumbers(5);

        //E10
        T2E10_String_Compare e10 = new T2E10_String_Compare();

        String s1_t1 = "abdggda";
        String s2_t1 = "abdgggda";
        int idx1 = e10.getStringIndex(s1_t1, s2_t1);
        System.out.println("Returned index: " + idx1);

        String s1_t2 = "iteso";
        String s2_t2 = "itesox";
        int idx2 = e10.getStringIndex(s1_t2, s2_t2);
        System.out.println("Returned index: " + idx2);

        String s1_t3 = "hola";
        String s2_t3 = "hzzla";
        int idx3 = e10.getStringIndex(s1_t3, s2_t3);
        System.out.println("Returned index: " + idx3);
    }
}
/**
 * package Ejercicios_tarea2;

public class Main {

    public static void main(String[] args) {

        // The application defines the data
        int[] data = {10, 20, 30, 40, 50};

        // The object receives the data during initialization
        T2E9_Array array = new T2E9_Array(data);

        array.printArray();

        System.out.println("Value: " + array.getValue(2));
    }
}
 */