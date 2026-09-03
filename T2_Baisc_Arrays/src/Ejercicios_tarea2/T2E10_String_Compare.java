/**
 * Analyzes two string sequences to locate the single character offset in the larger string
 * whose elimination results in strict equivalence with the base string.
 */
package Ejercicios_tarea2;

    /**
     * Default constructor for class instantiation.
     */
public class T2E10_String_Compare {

    public T2E10_String_Compare(){

    }
    
    /** 
     * Compares two strings using dual-index traversal to identify the removable character index in s2.
     *
     * @param s1 Base string reference.
     * @param s2 Target string with prospective extra character.
     * @return Zero-based index of character to remove in s2, or -1 if strings cannot match.
     */ 
    public int getStringIndex(String s1, String s2){

        int i = 0;
        int j = 0;
        int index = -1;
        boolean flag = false;

        if(s1.equals(s2)){
            System.out.println("Both Strings are the same");
            return index;
        }

        if(s1.length() < s2.length()){
            
            while(i < s1.length()){
                if(s1.charAt(i) == s2.charAt(j)){
                    i++;
                    j++;
                }
                else{
                    if(!flag){
                        flag = true;
                        index = j++;
                    }
                    else
                    {
                        System.out.println("s2 has more than one characters diff from s1, unable to get same strings");
                        return -1;
                    }
                    
                }
            }
            
        }
        else{
                System.out.println("Invalid case s1 length greater than s2");
                return index;
            }
        
        if(!flag){
            index = j;
        }
        System.out.println("The character at [" + index + "] can be removed from S2");
        return index;
        
    }
}
