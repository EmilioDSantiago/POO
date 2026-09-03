package shapes2d;

public class rectangle {

    private double base;
    private double height;
    
    public rectangle(double base, double height){
        this.base = base;
        this.height = height;
    }

    public void setBase(double base){
        if (base >= 1 && base <= 100){
            this.base = base;
        }
        else{
            System.out.println("Base must be between 1 and 100");
        }
        
    }

    public void setHeight(double height){
        if (height >= 1 && height <= 100){
            this.height = height;
        }
        else{
            System.out.println("Height must be between 1 and 100");
        }
    }

    public double area(){
        return base*height;
    }

    public double perimeter(){
        return 2*(base+height);
    }

    public void print(){
        System.out.println("Rectangle with base = " + this.base + " and height = " + this.height);
        System.out.println("Area = " + this.area() + " and Perimeter = " + this.perimeter());
    }

    // public static void main(String[] args) {
    //     rectangle r1 = new rectangle(5, 10);
    //     r1.print();
    // }
}
