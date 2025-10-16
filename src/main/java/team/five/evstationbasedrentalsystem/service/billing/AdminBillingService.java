package team.five.evstationbasedrentalsystem.service.billing;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminBillingService {
    private final BillingRepository billingRepository;

    public List<Billing> getAllBillings() {
        return billingRepository.findAll();
    }

    public Billing getBillingById(Long id) {
        return billingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found with id: " + id));
    }

    public void deleteBilling(Long id) {
        if (!billingRepository.existsById(id)) {
            throw new ResourceNotFoundException("Billing not found with id: " + id);
        }
        billingRepository.deleteById(id);
    }
}
