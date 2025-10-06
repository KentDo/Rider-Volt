package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.dto.request.VehicleConditionRequest;
import team.five.evstationbasedrentalsystem.entity.Booking;
import team.five.evstationbasedrentalsystem.entity.RentalContract;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.repository.RentalContractRepository;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class RentalContractService {

    private final RentalContractRepository contractRepo;

    public List<RentalContract> getContractsByUser(Long userId) {
        return contractRepo.findByUser_Id(userId); // ✅ sửa lại
    }

    // Check-in: gắn bookingId vào contract
    @Transactional
    public RentalContract checkIn(Long bookingId, User user, Vehicle vehicle) {
        RentalContract contract = new RentalContract();

        Booking booking = new Booking();
        booking.setBookingId(bookingId);

        contract.setBooking(booking);
        contract.setUser(user);
        contract.setVehicle(vehicle);
        contract.setStartTime(LocalDateTime.now());
        contract.setStatus(RentalContract.ContractStatus.PENDING);

        return contractRepo.save(contract);
    }
    
    // Xác nhận tình trạng xe (notes + photos JSON string)
    @Transactional
    public RentalContract confirmCondition(Long id, VehicleConditionRequest req) {
        RentalContract contract = contractRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
        if (contract.getStatus() == RentalContract.ContractStatus.CANCELLED) {
            throw new IllegalStateException("Contract is cancelled");
        }
        contract.setConditionNotes(req.getNotes());
        if (req.getPhotos() != null) {
            String json = String.join(",", req.getPhotos());
            contract.setConditionPhotos(json);
        }
        contract.setConditionConfirmedAt(LocalDateTime.now());
        // vẫn giữ trạng thái PENDING sau confirm condition
        return contractRepo.save(contract);
    }

    // Ký hợp đồng giấy tại chỗ
    @Transactional
    public RentalContract signOnPaper(Long id) {
        RentalContract contract = contractRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
        contract.setSignedOnPaper(true);
        contract.setSignedAt(LocalDateTime.now());
        contract.setStatus(RentalContract.ContractStatus.SIGNED);
        return contractRepo.save(contract);
    }

    // Bàn giao xe
    @Transactional
    public RentalContract handover(Long id) {
        RentalContract contract = contractRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
        contract.setStatus(RentalContract.ContractStatus.ACTIVE);
        return contractRepo.save(contract);
    }
}
