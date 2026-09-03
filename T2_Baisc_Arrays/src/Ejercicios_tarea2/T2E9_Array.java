/**
 * Processes an integer buffer to compute scalar sum, perform ascending bubble sort,
 * and identify a two-element pair that matches an expected target sum.
 */
package Ejercicios_tarea2;

    /**
     * Initializes the instance with an integer array reference.
     *
     * @param array Target integer array to evaluate.
     */ 
public class T2E9_Array {

    private int[] array;

    public T2E9_Array(int[] array){

        this.array = array;
    }

    /**
     * Computes the accumulated sum of all elements in the internal buffer.
     *
     * @return Total scalar sum.
     */
    public int ArraySum(){

        int sum = 0;

        for(int i = 0; i < this.array.length; i++){
            sum += this.array[i]; 
        }
        return sum;
    }

    /**
     * Creates an independent copy of the buffer and sorts it in ascending order using bubble sort.
     *
     * @return Newly allocated, sorted integer array.
     */
    public int[] sortArray(){

        int[] sorted_Array = new int[this.array.length];

        // Copy 
        for(int i = 0; i < this.array.length; i++){
            sorted_Array[i] = this.array[i];
        }

        for(int i = 0; i < sorted_Array.length - 1; i++){

            for(int j = 0; j < sorted_Array.length - 1 - i; j++){

                if(sorted_Array[j] > sorted_Array[j + 1]){

                    int temp = sorted_Array[j];
                    sorted_Array[j] = sorted_Array[j + 1];
                    sorted_Array[j + 1] = temp;
                }
            }
        }

        return sorted_Array;
    }

    /**
     * Searches for two elements matching the target sum via two-pointer convergence
     * on a sorted copy of the buffer and prints the result to stdout.
     *
     * @param sum Expected target sum value.
     */
    public void LocateNumbers(int sum){
        int expected_sum = sum;

        int ptr_left = 0;
        int ptr_right = this.array.length - 1;

        int[] temp_array = this.sortArray();

        while(ptr_left < ptr_right){

            int current_sum = temp_array[ptr_left] + temp_array[ptr_right];

            if(current_sum == expected_sum){

                System.out.println("The two numbers that added equal to the expected sum are: " + temp_array[ptr_left] + " and " + temp_array[ptr_right]
                );

                return;
            }
            else if(current_sum < expected_sum){

                ptr_left++;
            }
            else{

                ptr_right--;
            }
        }

        System.out.println("Array does not have two values that added equal to: " + sum);
    }
}
