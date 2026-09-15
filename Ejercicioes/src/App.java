package shapes2d;

public class App {
    public static void main(String[] args) throws Exception {
        Rectangle r1 = new Rectangle(5, 4);
        r1.print();
        Rectangle r2 = new Rectangle(5,10);
        r2.print();
        Rectangle r3 = new Rectangle(20,2);
        r3.print();

        System.out.println(r1.getCounter());


        //Si tiene static es una instancia de clase, si no es una instancia de objeto. Se accede con el nombre de la clase
        // System.out.println(r1.equals(r2));
        // System.out.println(r1.equals(r2));

    }
}
