package team.five.evstationbasedrentalsystem.dto.response;

import lombok.Data;
import team.five.evstationbasedrentalsystem.entity.Account;

@Data
public class RenterProfileResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String nationalId;
    private String driverLicense;
    private String avatarUrl; // full URL for frontend
    private String nationalIdImageUrl;      // NEW
    private String driverLicenseImageUrl;   // NEW
    private boolean verified;

    public static RenterProfileResponse fromEntity(Account account) {
        if (account == null) return null;

        RenterProfileResponse response = new RenterProfileResponse();
        response.setId(account.getId());
        response.setFullName(account.getName());
        response.setEmail(account.getEmail());
        response.setPhone(account.getPhone());
        response.setAvatarUrl(account.getAvatar());
        response.setNationalIdImageUrl(account.getCccdUrl());
        response.setDriverLicenseImageUrl(account.getGplxUrl());
        return response;
    }
}