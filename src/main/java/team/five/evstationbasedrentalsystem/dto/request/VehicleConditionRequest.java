package team.five.evstationbasedrentalsystem.dto.request;

import java.util.List;

public class VehicleConditionRequest {
    private String notes;
    private List<String> photos;

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos;
    }
}

