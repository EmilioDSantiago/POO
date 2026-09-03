/**
 * Allocates an integer buffer with pseudorandom data and safely handles
 * out-of-bounds indexing via structured exception interception.
 */
package Ejercicios_tarea2;


/**
     * Initializes internal array with the specified buffer capacity.
     *
     * @param size_array Element allocation count.
     */
public class T2E6_TryCatch {

    public int[] array;

    public T2E6_TryCatch(int size_array){

        this.setArray(size_array);

    }

    /**
     * Allocates array memory and populates indices with pseudorandom integers in [1, 20].
     *
     * @param size_array Number of elements to allocate.
     */
    public void setArray(int size_array){

        this.array = new int[size_array];

        for(int i = 0; i < size_array; i++){

            this.array[i] = (int)(Math.random()*20)+1;
        }
    }

    /**
     * Attempts to read an element at a target offset, catching and logging
     * ArrayIndexOutOfBoundsException if an invalid boundary is dereferenced.
     *
     * @param data Source integer array reference.
     * @param index Target element offset to query.
     * @return Value at index if within valid range, or -1 on caught boundary exception.
     */
    public int getValue(int[] data, int index){
        try {
            return data[index];
            
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("The index is out of range, try again, exception occured: "+ e);
            return -1;    
        }
    }
}
