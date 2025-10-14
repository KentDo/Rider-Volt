package team.five.evstationbasedrentalsystem.dto.response;

public class ProfileResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String nationalId;
    private String driverLicense;
    private String avatarUrl; // full URL for frontend
    private String nationalIdImageUrl;      // NEW
    private String driverLicenseImageUrl;   // NEW
    private boolean emailVerified;
    // constructors/getters/setters


    public ProfileResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public String getDriverLicense() {
        return driverLicense;
    }

    public void setDriverLicense(String driverLicense) {
        this.driverLicense = driverLicense;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getNationalIdImageUrl() {
        return nationalIdImageUrl;
    }

    public void setNationalIdImageUrl(String nationalIdImageUrl) {
        this.nationalIdImageUrl = nationalIdImageUrl;
    }

    public String getDriverLicenseImageUrl() {
        return driverLicenseImageUrl;
    }

    public void setDriverLicenseImageUrl(String driverLicenseImageUrl) {
        this.driverLicenseImageUrl = driverLicenseImageUrl;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public ProfileResponse(Long id, String fullName, String email, String phone, String nationalId, String driverLicense, String avatarUrl, String nationalIdImageUrl, String driverLicenseImageUrl, boolean emailVerified) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.nationalId = nationalId;
        this.driverLicense = driverLicense;
        this.avatarUrl = avatarUrl;
        this.nationalIdImageUrl = nationalIdImageUrl;
        this.driverLicenseImageUrl = driverLicenseImageUrl;
        this.emailVerified = emailVerified;
    }
}