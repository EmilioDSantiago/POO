package shapes2d;

public class Singleton {
    private static Singleton instance = null;
    private Singleton() {
// Algún proceso de inicialización
    }
    public static Singleton getInstance() {
    if(instance == null) instance = new Singleton();
        return instance;
    }
}