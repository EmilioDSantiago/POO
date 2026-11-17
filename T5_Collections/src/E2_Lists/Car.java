package E2_Lists;

public class Car extends Vehicle {

    private double efficiency;


    public Car(String b, String c, double e){

        super(b,c);
        this.efficiency = e;

    }

    @Override
    public double getEfficiency(){
        return this.efficiency;
    }

}
