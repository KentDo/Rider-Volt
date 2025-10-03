package team.five.evstationbasedrentalsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EvStationBasedRentalSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvStationBasedRentalSystemApplication.class, args);
        System.out.println("http://localhost:8080/swagger-ui/index.htmls");
    }


}
