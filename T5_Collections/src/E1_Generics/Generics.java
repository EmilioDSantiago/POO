package E1_Generics;

public class Generics {

    public static void main(String[] args) {

        String receiver = "Carlos";
        String description = "Book";
        int value = 100;

        Gift<String> gift1 = new Gift<>(description);
        gift1.wrap();
        System.out.println(gift1.getStatus());


        Gift<Integer> gift2 = new Gift<>(value);
        System.out.println(gift2.getStatus());

        Register<String, String> register1 = new Register<>(receiver, description);
        System.out.println(register1.getEntry());
    }

}
