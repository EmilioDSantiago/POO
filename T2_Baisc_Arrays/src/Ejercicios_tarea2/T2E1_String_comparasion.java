package Ejercicios_tarea2;

public class T2E1_String_comparasion {

    public void Strings(){
        String s1 = "ITESO Universidad Jesuita de Guadalajara ";
        String s2 = "ITESO Universidad";
        String s3 = new String("ITESO Universidad");
        String s4 = s2.concat(" Jesuita de Guadalajara ");
        String s5 = s1.toLowerCase().trim();
        System.out.println(s1 == s2); //This will print a 0 (false) because we are comparing two different objects that doesnt store the same string so the location in memory is diff.
        System.out.println(s2 == s3); //This will print a 0 (false), because although the string is the same, they are two different objects in memory this because s3 uses the "new" operator to create a new object in memory.
        System.out.println(s2.equals(s3)); //This will print a 1 (true) because the method "equals" compares the string itself
        System.out.println(s1.equals(s4)); //This will print a 1 (true) because the method "equals" compares the string itself
        System.out.println(s5.equals(s4.toLowerCase())); //this will print a 0 (false) because the method "equals" compares the string itself and s5 has a space at the end of the string and s4 doesn't have it.
    }
}
