package Videogame;

public class App {
    public static void main(String[] args) throws Exception {

        Videogame[] arr = new Videogame[5];
        arr[0] = new Videogame("The Legend of Zelda: Breath of the Wild", "Action-adventure", "Nintendo", "Nintendo Switch", 59.99);
        arr[1] = new Videogame("The Witcher 3: Wild Hunt", "Action role-playing", "CD Projekt Red", "PC, PlayStation 4, Xbox One", 39.99);
        arr[2] = new Videogame("Red Dead Redemption 2", "Action-adventure", "Rockstar Games", "PlayStation 4, Xbox One, PC", 59.99);
        arr[3] = new Videogame("Super Mario Odyssey", "Platform", "Nintendo", "Nintendo Switch", 59.99);
        arr[4] = new Videogame("God of War", "Action-adventure", "Santa Monica Studio", "PlayStation 4", 49.99);

        /* FOR */
        for(int i = 0; i < arr.length; i++){
            System.out.println(arr[i]);
            System.out.println();
        }

        /* TOTAL VIDEJUEGOS */

        System.out.println("Total: " + Videogame.getTotalVideojuegos());

        /* to string */
        System.out.println(arr[0].toString());

        /* EQUALS */
        System.out.println("arr[0] equals arr[0]: " + arr[0].equals(arr[0]));
        System.out.println("arr[0] equals arr[1]: " + arr[0].equals(arr[1]));
        System.out.println("arr[0] equals non videogame object: " + arr[0].equals("String Object"));


        /* MAS CARO */
        System.out.println("arr[0] esMasCaro arr[1]: " + arr[0].esMasCaro(arr[1]));
        System.out.println("arr[1] esMasCaro arr[0]: " + arr[1].esMasCaro(arr[0]));
        System.out.println("arr[0] esMasCaro arr[2]: " + arr[0].esMasCaro(arr[2]));


        /* BUSCAR */
        buscar(3, arr);
        buscar(0, arr);
        buscar(99, arr);

        /* COMPARAR */
        compararVideojuegos(arr[0].getNombre(), arr[0].getNombre());
        compararVideojuegos(arr[0].getNombre(), arr[1].getNombre());

        /* SALIR */
    
        System.out.println("Salir code: " + salir());

    }


    public static void buscar (int id, Videogame[] arr){

        int index = 0;
        boolean flag = false;

        while(index < arr.length){

            if(arr[index].getID() == id){

                System.out.println(arr[index].toString());
                flag = true;
                break;

            }
            else{
                index++;
            }
        }
        if(!flag){
            System.out.println("NO encontado");
        }
    }

    public static void mostrarVideojuegos(Videogame[] arr){

        int index = 0;
        while(index < arr.length){
            
            System.out.println(arr[index].toString());
            index++;
        }

    }

    public static void compararVideojuegos(String vj1, String vj2){
        if(vj1.equals(vj2)){
            System.out.println("Si son iguales");
        }
        else{
            System.out.println("No son iguales");
        }
    }

    public static int salir(){
        return 1;
    }

}
