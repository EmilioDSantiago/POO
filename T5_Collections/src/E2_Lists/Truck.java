package E2_Lists;

public class Truck extends Vehicle{

    private double efficiency;


    public Truck(String b, String c, double e){

        super(b,c);
        this.efficiency = e;

    }

    @Override
    public double getEfficiency(){
        return this.efficiency;
    }
    

}
