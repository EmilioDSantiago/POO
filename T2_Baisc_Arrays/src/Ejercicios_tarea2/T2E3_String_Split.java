package Ejercicios_tarea2;
/**
 * Splits an input sentence into tokens using whitespace delimiters
 * and computes the occurrence count of a specified target word.
 */
public class T2E3_String_Split {

    private String phrase;
    
    /**
     * Initializes the instance with a sanitized target phrase.
     *
     * @param phrase Raw input string to evaluate.
     */
    public T2E3_String_Split(String phrase){
        this.setPhrase(phrase);
    }

    /**
     * Normalizes and stores the target phrase in lowercase.
     *
     * @param phrase Raw input string.
     */
    public void setPhrase(String phrase){
        this.phrase = phrase.toLowerCase();
    }

    /**
     * Tokenizes the stored phrase by whitespace, counts exact matches
     * against target word, and prints the result to stdout.
     *
     * @param word_search Target substring token to count.
     */
    public void splitPhrase(String word_search){

        int word_counter = 0;
        String[] phrase_array = this.phrase.split(" ");

        for(int i = 0; i <= phrase_array.length-1;i++){
            if(phrase_array[i].equals(word_search)){
                word_counter++;
            }
        }
        System.out.println("The word you are searching for: " + word_search + " appears in phrase: " + word_counter + " times");
    }
}
