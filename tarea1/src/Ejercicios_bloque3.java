import javax.swing.JOptionPane;

public class Ejercicios_bloque3 {

    public void ejercicio1_bloque3() {

        String nombre = JOptionPane.showInputDialog("Escribe tu nombre");
        String apellido_p = JOptionPane.showInputDialog("Escribe tu apellido paterno");
        String apellido_m = JOptionPane.showInputDialog("Escribe tu apellido materno");

        //toUpperCase converts all the String into uppercase
        System.out.println(apellido_p.toUpperCase() + ", "
                + apellido_m.toUpperCase() + ", "
                + nombre.toUpperCase());
    }


    public void ejercicio2_bloque3() {

        String velocidad_promedio = JOptionPane.showInputDialog("Ingresa la velocidad promedio del viaje en km/h");

        String distancia = JOptionPane.showInputDialog("Ingresa la distancia faltante del viaje en km");

        String tiempo = JOptionPane.showInputDialog("Ingresa el tiempo en el que se requiere llegar en minutos");

        //JOptionPane returns Strings, so we need to convert them to numbers
        double velocidad = Double.parseDouble(velocidad_promedio);
        double distancia_km = Double.parseDouble(distancia);
        double tiempo_min = Double.parseDouble(tiempo);

        //Time = distance / velocity, but the result is in hours
        double tiempo_viaje = distancia_km / velocidad;

        //We convert the time from hours to minutes
        tiempo_viaje = tiempo_viaje * 60;

        if (tiempo_viaje <= tiempo_min) {
            System.out.println("Llegaras a tiempo a tu destino");
        } else {
            System.out.println("No llegaras a tiempo a tu destino");
        }
    }


    public void ejercicio3_bloque3() {

        String lenguaje = JOptionPane.showInputDialog(
                "Escribe tu lenguaje de programacion favorito");

        //equalsIgnoreCase ignores uppercase and lowercase
        if (lenguaje.equalsIgnoreCase("Java")) {
            System.out.println("Su lenguaje es el más popular");
        }
        else if (lenguaje.equalsIgnoreCase("C")) {
            System.out.println("Su lenguaje es el segundo más popular");
        }
        else if (lenguaje.equalsIgnoreCase("Python")) {
            System.out.println("Su lenguaje es el tercero más popular");
        }
        else {
            System.out.println("Su lenguaje no es popular o no existe");
        }
    }


    public void ejercicio4_bloque3() {

        String mes = JOptionPane.showInputDialog("Escribe el nombre del mes");
        int año = Integer.parseInt(
                JOptionPane.showInputDialog("Escribe el año"));

        int dias;

        //We use switch to determine the number of days depending on the month
        switch (mes.toLowerCase()) {

            case "enero":
            case "marzo":
            case "mayo":
            case "julio":
            case "agosto":
            case "octubre":
            case "diciembre":
                dias = 31;
                break;

            case "abril":
            case "junio":
            case "septiembre":
            case "noviembre":
                dias = 30;
                break;

            case "febrero":

                //A leap year is divisible by 4, but not by 100,
                //unless it is also divisible by 400
                if ((año % 4 == 0 && año % 100 != 0)
                        || año % 400 == 0) {
                    dias = 29;
                } else {
                    dias = 28;
                }
                break;

            default:
                dias = 0;
                break;
        }

        if (dias != 0) {
            System.out.println("El mes tiene " + dias + " dias");
        } else {
            System.out.println("El mes no existe");
        }
    }


    public void ejercicio5_bloque3() {

        int x = 10;
        int y = 5;
        boolean a = false;

        //1. x -= 2 is the same as x = x - 2
        x -= 2;
        //x = 8

        //2. y *= x is the same as y = y * x
        y *= x;
        //y = 5 * 8 = 40

        //3. |= is the OR assignment operator
        a |= true;
        //false OR true = true

        //4. >>= shifts the bits to the right
        x >>= 2;
        //8 >> 2 = 2

        System.out.println("x = " + x);
        System.out.println("y = " + y);
        System.out.println("a = " + a);
    }
}