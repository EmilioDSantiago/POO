package E1_Generics;

public class Register <K, V>{
    
    private K receiver;
    private V gift;

    Register(K receiver, V gift){
        this.receiver = receiver;
        this.gift = gift;
    }

    public K getReceiver() {
        return this.receiver;
    }

    public V getGift() {
        return this.gift;
    }

    public String getEntry(){
        return this.receiver + " -> " + this.gift;
    }

}
