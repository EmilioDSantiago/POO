import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;


public class App {
    public static void main(String[] args) throws Exception {
        
        LocalDate d1 = LocalDate.now();
        LocalDate d2 = LocalDate.of(2015, 10, 23);

        if(d1.isAfter(d2)){
            System.out.println("d1 is after d2");
        }

        d1 = d1.plusWeeks(2).minusYears(4);
        System.out.println("d1: " + d1);

        LocalTime t1 = LocalTime.now();
        System.out.println("t1: " + t1);

        LocalDateTime dt1 = LocalDateTime.of(d2, t1);
        System.out.println("dt1: " + dt1);
        
    }
}
