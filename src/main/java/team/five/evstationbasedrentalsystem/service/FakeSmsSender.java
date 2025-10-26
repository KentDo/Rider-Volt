package team.five.evstationbasedrentalsystem.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("dev")
public class FakeSmsSender implements SmsSender {
    @Override
    public void sendSms(String phoneNumber, String message) {
        // Print to console for developers
        System.out.println("=== [FAKE SMS - DEV MODE] ===");
        System.out.println("To: " + phoneNumber);
        System.out.println("Message: " + message);
        System.out.println("=============================");
    }
}
