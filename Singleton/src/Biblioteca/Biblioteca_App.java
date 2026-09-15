package Biblioteca;

public class Biblioteca_App {

    public static Biblioteca_App instance = null;


    public Biblioteca_App getIntance(){

        if(instance == null){
            instance = new Biblioteca_App();
            return instance;
        }
        else{
            return instance;
        }
    }

    private Biblioteca_App(){
        String user = "Admin";
        String pswd = "123";
    }
}
