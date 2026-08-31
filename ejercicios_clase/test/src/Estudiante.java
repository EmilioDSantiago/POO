public class Estudiante {
    
    private String name;
    private String carrera;
    protected String expediente;

    public Estudiante(String name, String carrera, String expediente) {
        this.name = name;
        this.carrera = carrera;
        this.expediente = expediente;
    }

    public void displayInfo() {
        System.out.println("Nombre: " + name);
        System.out.println("Carrera: " + carrera);
        System.out.println("Expediente: " + expediente);
    }
}
