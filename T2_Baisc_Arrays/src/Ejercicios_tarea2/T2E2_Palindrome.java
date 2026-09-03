/**
 * Validates whether a given string is a palindrome.
 * Sanitizes input by converting to lowercase and stripping whitespace.
 */
package Ejercicios_tarea2;

public class T2E2_Palindrome {

    private String Palindrome;
    private int Palindrome_length;

    /**
     * Initializes the instance with a sanitized target string and its length.
     *
     * @param wrd Raw input string to evaluate.
     */
    public T2E2_Palindrome(String wrd){

        this.setPalindrome(wrd);
        this.Palindrome_length = this.Palindrome.length();
    }

    /**
     * Normalizes the string to lowercase and removes all whitespace.
     *
     * @param wrd Raw input string.
     */
    public void setPalindrome(String wrd){
        this.Palindrome = wrd.toLowerCase().replace(" ","");
        this.Palindrome_length = this.Palindrome.length();
    }

    /**
     * Checks palindrome symmetry using two-pointer index comparison towards the center.
     * Prints the validation result to stdout.
     */

    public void isPalindrome(){

        int ptr = (this.Palindrome_length) - 1;
        boolean flag = true;

        for(int i = 0; i <= (this.Palindrome_length) / 2; i++){

            if(this.Palindrome.charAt(i) != this.Palindrome.charAt(ptr)){
               flag = false;
                break;
            }
            else{
                ptr--;
            }
        }
        if(flag){
             System.out.println("Is a palindrome");
        }
        else{
            System.out.println("Is not a palindrome");
        }

    }
}
