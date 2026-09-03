package Ejercicios_tarea2;

import java.util.Arrays;

/**
 * Generates an M x N integer matrix populated with pseudorandom values in the range [1, 20],
 * providing routines for formatting, row-wise accumulation, and full matrix summation.
 */
public class T2E5_Matrix {

    int[][] matrix;

        /**
     * Allocates and populates the 2D array buffer.
     *
     * @param rows Row dimension count.
     * @param cols Column dimension count.
     */

    public T2E5_Matrix(int rows, int cols){
        this.setMatrix(rows, cols);
    }


    /**
     * Instantiates internal 2D array and fills each index with a pseudorandom int in [1, 20].
     *
     * @param rows Target row capacity.
     * @param cols Target column capacity.
     */
    public void setMatrix(int rows, int cols){
        this.matrix =  new int[rows][cols];

        for(int i = 0; i < rows;i++){
            for(int j = 0; j < cols; j++){
                this.matrix[i][j] = (int)(Math.random()*20)+1;
            }
        }
    }

    /**
     * Serializes and prints the 2D array representation to stdout using Arrays.deepToString.
     */
    public void printMatrix(){
        System.out.println(Arrays.deepToString(this.matrix));
    }

    /**
     * Computes and prints the arithmetic sum of elements for each individual row.
     */
    public void sumMatrix_row(){
        int sum = 0;

        for(int i = 0; i < this.matrix.length; i++){

            for(int j = 0; j < this.matrix[i].length;j++){

                sum += this.matrix[i][j];
            }

            System.out.println("The value of the sum of all row["+ i + "] elements is: " + sum);
            sum = 0;
        }
    }

    /**
     * Computes and prints the scalar sum of all elements across the entire matrix.
     */
    public void total_sum_Matrix(){
         int sum = 0;

        for(int i = 0; i < this.matrix.length; i++){

            for(int j = 0; j < this.matrix[i].length;j++){

                sum += this.matrix[i][j];
            }
        }
        System.out.println("The value of the sum of all the matrix  is: " + sum);
    }
}
