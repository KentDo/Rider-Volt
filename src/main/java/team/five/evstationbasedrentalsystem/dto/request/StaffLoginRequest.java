package team.five.evstationbasedrentalsystem.dto.request;

import lombok.Data;

@Data
public class StaffLoginRequest {
    private String email;
    private String password;
}
