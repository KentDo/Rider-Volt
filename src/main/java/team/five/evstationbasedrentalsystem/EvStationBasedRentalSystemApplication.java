package team.five.evstationbasedrentalsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableAsync
@EnableScheduling
public class EvStationBasedRentalSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvStationBasedRentalSystemApplication.class, args);
        System.out.println("http://localhost:8080/swagger-ui/index.html");
    }
}
