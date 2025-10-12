package team.five.evstationbasedrentalsystem.dto.request;

import lombok.Data;

import java.util.List;
@Data
public class VehicleConditionRequest {
    private String notes;
    private List<String> photos;
}

