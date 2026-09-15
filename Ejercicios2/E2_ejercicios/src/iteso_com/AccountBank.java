package iteso_com;

public class AccountBank{

    private String name;
    private double balance;
    private int accountNum;

    public AccountBank(){

    }

    public AccountBank(String name, final int accountNum){
            this.name = name;
            this.accountNum = accountNum;
            this.balance = 0;
        }

    public AccountBank(String name, final int accountnum, double balance){
        this.name = name;
        this.accountnum = accountNum;
        this.balance = balance;
    }

    public String getName(){
        return this.name;
    }

    public double getBalance(){
        return this.balance;
    }

    public void Deposit(double value){
        this.balance+=value;
    }

    public double withdraw(double value){

        if(value <= 0){
            System.out.println("Invalid withdraw amount");
            return -1;
        }

        if(this.balance < value){
            System.out.println("The amount requested is higher than the balance");
            return -1;
        }
        else
        {
            System.out.println("Amount substracted from balance succefull");
            this.balance-=value;
            return 1;
        }
    }

    public void dispplayInfo(){
        System.out.println("Name: " + this.name);
        System.out.println("AccountNumber: " + this.accountNum);
        System.out.println("Balance: " + this.balance);
    }
}
