package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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

    // Ký hợp đồng
    public RentalContract signContract(Long id, String signedDocUrl) {
        RentalContract contract = contractRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
        contract.setSignedDocUrl(signedDocUrl);
        contract.setStatus(RentalContract.ContractStatus.SIGNED);
        return contractRepo.save(contract);
    }

    // Bàn giao xe
    public RentalContract handover(Long id) {
        RentalContract contract = contractRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
        contract.setStatus(RentalContract.ContractStatus.ACTIVE);
        return contractRepo.save(contract);
    }
}
