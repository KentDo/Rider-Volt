package team.five.evstationbasedrentalsystem.service.impl;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.request.RenterUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.RenterProfileResponse;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.service.CloudinaryService;
import team.five.evstationbasedrentalsystem.service.RenterService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RenterServiceImpl implements RenterService {
    private final AccountRepository accountRepository;
    private final BillingRepository billingRepository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;
    private final ObjectProvider<CloudinaryService> cloudinaryServiceProvider;

    @Override
    public RenterProfileResponse getProfile(Long userId) {
        Account account = getAccountById(userId);
        return RenterProfileResponse.fromEntity(account);
    }

    @Override
    @Transactional
    public RenterProfileResponse updateProfile(Long userId, RenterUpdateRequest request, MultipartFile avatar) {
        Account account = getAccountById(userId);

        if (request != null) {
            // Chỉ cập nhật nếu phone được cung cấp và không rỗng
            if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
                account.setPhone(request.getPhone());
            }
            // Chỉ cập nhật nếu name được cung cấp và không rỗng
            if (request.getName() != null && !request.getName().trim().isEmpty()) {
                account.setName(request.getName());
            }
            // Chỉ cập nhật nếu password được cung cấp và không rỗng
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                account.setPassword(passwordEncoder.encode(request.getPassword()));
            }
        }

        // Cập nhật avatar nếu được cung cấp và không rỗng
        if (avatar != null && !avatar.isEmpty()) {
            CloudinaryService cloudinaryService = cloudinaryServiceProvider.getIfAvailable();
            if (cloudinaryService != null) {
                cloudinaryService.deleteAsset(account.getAvatar());
                CloudinaryService.UploadResult uploadResult =
                        cloudinaryService.uploadAvatar(avatar, userId);
                account.setAvatar(uploadResult.secureUrl());
            } else {
                account.setAvatar(avatar.getOriginalFilename());
            }
        }

        account = accountRepository.save(account);
        return RenterProfileResponse.fromEntity(account);
    }

    @Override
    @Transactional
    public RenterProfileResponse updateGPLX(Long userId, MultipartFile gplx) {
        Account account = getAccountById(userId);
        if (gplx == null || gplx.isEmpty()) {
            return RenterProfileResponse.fromEntity(account);
        }

        CloudinaryService cloudinaryService = cloudinaryServiceProvider.getIfAvailable();
        if (cloudinaryService != null) {
            cloudinaryService.deleteAsset(account.getGplxUrl());
            CloudinaryService.UploadResult uploadResult =
                    cloudinaryService.uploadDocument(gplx, userId, "driver_license");
            account.setGplxUrl(uploadResult.secureUrl());
        } else {
            account.setGplxUrl(gplx.getOriginalFilename());
        }
        account = accountRepository.save(account);
        return RenterProfileResponse.fromEntity(account);
    }

    @Override
    @Transactional
    public RenterProfileResponse updateCCCD(Long userId, MultipartFile cccd) {
        Account account = getAccountById(userId);
        if (cccd == null || cccd.isEmpty()) {
            return RenterProfileResponse.fromEntity(account);
        }

        CloudinaryService cloudinaryService = cloudinaryServiceProvider.getIfAvailable();
        if (cloudinaryService != null) {
            cloudinaryService.deleteAsset(account.getCccdUrl());
            CloudinaryService.UploadResult uploadResult =
                    cloudinaryService.uploadDocument(cccd, userId, "national_id");
            account.setCccdUrl(uploadResult.secureUrl());
        } else {
            account.setCccdUrl(cccd.getOriginalFilename());
        }
        account = accountRepository.save(account);
        return RenterProfileResponse.fromEntity(account);
    }

    @Override
    public List<RenterBillingResponse> getBillingHistory(Long userId, String status) {
        List<Billing> billings;
        if (status != null) {
            BillingStatus billingStatus = BillingStatus.valueOf(status.toUpperCase());
            billings = billingRepository.findByRenterIdAndStatus(userId, billingStatus);
        } else {
            billings = billingRepository.findByRenterId(userId);
        }

        return billings.stream()
                .map(RenterBillingResponse::new)
                .collect(Collectors.toList());
    }

    private Account getAccountById(Long userId) {
        return accountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + userId));
    }
}
