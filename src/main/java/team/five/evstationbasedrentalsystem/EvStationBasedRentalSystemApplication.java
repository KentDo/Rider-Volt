package team.five.evstationbasedrentalsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableAsync
public class EvStationBasedRentalSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvStationBasedRentalSystemApplication.class, args);
        System.out.println("http://localhost:8080/swagger-ui/index.html");
    }
}
