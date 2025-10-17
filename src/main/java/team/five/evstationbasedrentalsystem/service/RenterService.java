package team.five.evstationbasedrentalsystem.service;

import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.request.RenterUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.RenterProfileResponse;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;

import java.util.List;

public interface RenterService {
    RenterProfileResponse getProfile(Long userId);
    RenterProfileResponse updateProfile(Long userId, RenterUpdateRequest request, MultipartFile avatar);
    RenterProfileResponse updateGPLX(Long userId, MultipartFile gplx);
    RenterProfileResponse updateCCCD(Long userId, MultipartFile cccd);
    List<RenterBillingResponse> getBillingHistory(Long userId, String status);
}
