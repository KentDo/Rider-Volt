package team.five.evstationbasedrentalsystem.service.billing;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.response.billing.AdminBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminBillingService {
    private final BillingRepository billingRepository;

    public List<AdminBillingResponse> getAllBillings() {
        return billingRepository.findAll()
                .stream()
                .map(AdminBillingResponse::new)
                .collect(Collectors.toList());
    }

    public List<AdminBillingResponse> getBillingsByStatus(BillingStatus status) {
        return billingRepository.findByStatus(status.name())
                .stream()
                .map(AdminBillingResponse::new)
                .collect(Collectors.toList());
    }

    public AdminBillingResponse getBillingById(Long id) {
        Billing billing = billingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + id));
        return new AdminBillingResponse(billing);
    }

    public void deleteBilling(Long id) {
        if (!billingRepository.existsById(id)) {
            throw new ResourceNotFoundException("Billing not found with id: " + id);
        }
        billingRepository.deleteById(id);
    }
}
