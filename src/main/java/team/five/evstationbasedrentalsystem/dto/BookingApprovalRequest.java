package team.five.evstationbasedrentalsystem.dto;

import lombok.Data;

@Data
public class BookingApprovalRequest {
    private Long bookingId;
    private Long staffId;
    private String status;  // "APPROVED" or "DENIED"
    private String photoUrl;
    private String note;
}