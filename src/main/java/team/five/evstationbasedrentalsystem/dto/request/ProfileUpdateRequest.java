package team.five.evstationbasedrentalsystem.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileUpdateRequest {
    private String fullName;
    private String email;
    private String phone;
    private String nationalId;
    private String driverLicense;
}
