package shapes2d;

public class Rectangle {
    //Atributos
    private double base;
    private double height;

    private static int counter = 0;
    //Métodos
    //Método constructor
    public Rectangle(double base, double height){
        setBase(base);
        setHeight(height);
        counter++;
    }

    //Setters
    //Si esta fuera del rango el valor de base(b) mando mensaje
    public void setBase(double b){
        if( b>=1 && b<= 100){
            this.base = b;
        }else{
            System.out.println("Error valor inválido");
        }
    }
    //Si esta fuera del rango el valor de height(h), lo cambio a 0
    public void setHeight(double h){
        this.height = ( h>=1 && h<= 100) ? h : 0;
    }
    //Métodos
    public double area(){
        return base*height;
    
    }
    public double perimeter(){
        return 2*(base+height);
    }

    public void print(){
        System.out.println("Override - Rectangle with base = "+ this.base + " height= "+this.height);
        System.out.println("Área= "+ area() + " perimeter = "+ perimeter());
    }


        // /* Para probar cuál toString() llama..comentariza este método
        // * Y ejecuto el código cliente(donde esta el main) */
        // @Override
    public String toString(){
        String msg = String.format("Override -Rectangle with base= "+ this.base + " height= "+this.height);
        return msg;
    }

    public boolean equals(Object o){
        if(this == o){
            return true;
        }

        if(o instanceof Rectangle){
            Rectangle otroRec = (Rectangle) o;

            return this.base == otroRec.base && this.height == otroRec.height;
        }
        else{
            return false;
        }
    }

    public int getCounter(){
        return counter;
    }
}
// package shapes2d;

// public class rectangle {

//     private double base;
//     private double height;
    
//     public rectangle(double base, double height){
//         this.base = base;
//         this.height = height;
//     }

//     public void setBase(double base){
//         if (base >= 1 && base <= 100){
//             this.base = base;
//         }
//         else{
//             System.out.println("Base must be between 1 and 100");
//         }
        
//     }

//     public void setHeight(double height){
//         if (height >= 1 && height <= 100){
//             this.height = height;
//         }
//         else{
//             System.out.println("Height must be between 1 and 100");
//         }
//     }

//     public double area(){
//         return base*height;
//     }

//     public double perimeter(){
//         return 2*(base+height);
//     }

//     public void print(){
//         System.out.println("Rectangle with base = " + this.base + " and height = " + this.height);
//         System.out.println("Area = " + this.area() + " and Perimeter = " + this.perimeter());
//     }

    // public static void main(String[] args) {
    //     rectangle r1 = new rectangle(5, 10);
    //     r1.print();
    // }

