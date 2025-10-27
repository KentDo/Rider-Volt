package team.five.evstationbasedrentalsystem.service;

import org.springframework.stereotype.Service;

@Service
public class MockSmsSender implements SmsSender {

    @Override
    public void sendSms(String phoneNumber, String message) {
        System.out.println("📱 [FAKE SMS] To: " + phoneNumber);
        System.out.println("💬 Message: " + message);
    }
}
