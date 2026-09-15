package Videogame;

public class Videogame {


    private static int contadorVideojuego;
    private final int id_videojuego;
    private String nombre_videojuego;
    private String genero;
    private String desarrollador;
    private String plataforma;
    private double precio;

    public Videogame(String nombre, String genero, String desarrollador, String plataforma, double precio){


        this.setNombre(nombre);
        this.setGenero(genero);
        this.setDesarrollador(desarrollador);
        this.setPlataforma(plataforma);
        this.setPrecio(precio);
        this.id_videojuego = contadorVideojuego+=1;

    }


    public void setNombre(String nombre){
        this.nombre_videojuego = nombre.toUpperCase();
    }

    public String getNombre(){
        return this.nombre_videojuego;
    }

    
    public void setGenero(String genero){
        this.genero = genero.toUpperCase();
    }

    public String getGenero(){
        return this.genero;
    }

    public void setDesarrollador(String desarrollador){
        this.desarrollador = desarrollador.toUpperCase();
    }

    public String getDesarrollador(){
        return this.desarrollador;
    }

    public void setPlataforma(String plataforma){
        this.plataforma = plataforma.toUpperCase();
    }

    public String getPlataforma(){
        return this.plataforma;
    }

    public void setPrecio(double precio){
       if(precio > 0){
        this.precio = precio;
       }
       else{
        System.out.println("El precio ingresado es menor a 0, precio invalido");
       }
    }

    public double getPrecio(){
        return this.precio;
    }

    public int getID(){
        return this.id_videojuego;
    }

    public static int getTotalVideojuegos(){
        return contadorVideojuego;
    }

    @Override 
    public String toString() { 

        return "ID: " + this.id_videojuego + 
               "\nNombre: " + this.nombre_videojuego + 
               "\nGénero: " + this.genero + 
               "\nDesarrollador: " + this.desarrollador + 
               "\nPlataforma: " + this.plataforma + 
               "\nPrecio: $" + this.precio; 
    }

    @Override 
    public boolean equals(Object o) {

        if(o instanceof Videogame){

            Videogame otro = (Videogame) o;
            return this.id_videojuego == otro.id_videojuego;

        }

        return false;
        
    }

    public boolean esMasCaro(Videogame otro){
        if(this.precio > otro.precio){
            return true;
        }
   
        return false;

    }
}
