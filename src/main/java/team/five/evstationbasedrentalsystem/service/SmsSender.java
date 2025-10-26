package team.five.evstationbasedrentalsystem.service;

public interface SmsSender {
    void sendSms(String phoneNumber, String message);
}
