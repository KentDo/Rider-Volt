package team.five.evstationbasedrentalsystem.service.impl;

import lombok.RequiredArgsConstructor;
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
import team.five.evstationbasedrentalsystem.service.RenterService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RenterServiceImpl implements RenterService {
    private final AccountRepository accountRepository;
    private final BillingRepository billingRepository;
    private final PasswordEncoder passwordEncoder;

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
            if (request.getPhone() != null) {
                account.setPhone(request.getPhone());
            }
            if (request.getName() != null) {
                account.setName(request.getName());
            }
            if (request.getPassword() != null) {
                account.setPassword(passwordEncoder.encode(request.getPassword()));
            }
        }

        // Temporarily store the filename instead of uploading to Cloudinary
        if (avatar != null) {
            account.setAvatar(avatar.getOriginalFilename());
        }

        account = accountRepository.save(account);
        return RenterProfileResponse.fromEntity(account);
    }

    @Override
    @Transactional
    public RenterProfileResponse updateGPLX(Long userId, MultipartFile gplx) {
        Account account = getAccountById(userId);
        // Temporarily store the filename instead of uploading to Cloudinary
        account.setGplxUrl(gplx.getOriginalFilename());
        account = accountRepository.save(account);
        return RenterProfileResponse.fromEntity(account);
    }

    @Override
    @Transactional
    public RenterProfileResponse updateCCCD(Long userId, MultipartFile cccd) {
        Account account = getAccountById(userId);
        // Temporarily store the filename instead of uploading to Cloudinary
        account.setCccdUrl(cccd.getOriginalFilename());
        account = accountRepository.save(account);
        return RenterProfileResponse.fromEntity(account);
    }

    @Override
    public List<RenterBillingResponse> getBillingHistory(Long userId, String status) {
        List<Billing> billings;
        if (status != null) {
            BillingStatus billingStatus = BillingStatus.valueOf(status.toUpperCase());
            billings = billingRepository.findByRenterIdAndStatus(userId, billingStatus.toString());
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
