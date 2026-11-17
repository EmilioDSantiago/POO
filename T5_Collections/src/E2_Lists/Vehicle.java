package E2_Lists;

public abstract class Vehicle {

    private String brand;
    private String model;

    public Vehicle(String b, String m){

        this.brand = b;
        this.model = m;
    }

    public abstract double getEfficiency();

    @Override 
    public String toString(){
        return brand + " " + model;
    }

}
