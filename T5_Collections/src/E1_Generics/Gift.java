package E1_Generics;

public class Gift <T>{

    private T gift;
    private Boolean wrapped = false;

    public Gift(T gift){
        this.gift = gift;
    }

    public T getGift() {
        return this.gift;
    }

    public String getStatus(){
        return this.wrapped ? this.gift + " wrapped" : this.gift + " unwrapped";
    }

    public void wrap(){
        this.wrapped = true;
    }

    public boolean isWrapped() {
        return this.wrapped;
    }

}
