package com.minehaul.equipment.service;

import com.minehaul.common.exception.BadRequestException;
import com.minehaul.common.exception.ResourceNotFoundException;
import com.minehaul.equipment.model.Equipment;
import com.minehaul.equipment.model.RentalBooking;
import com.minehaul.equipment.repository.EquipmentRepository;
import com.minehaul.equipment.repository.RentalBookingRepository;
import com.minehaul.payment.service.EscrowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RentalBookingRepository rentalBookingRepository;
    private final EscrowService escrowService;

    public Equipment createListing(Equipment equipment) {
        equipment.setCreatedAt(LocalDateTime.now());
        equipment.setUpdatedAt(LocalDateTime.now());
        equipment = equipmentRepository.save(equipment);
        log.info("Equipment listed: {} by owner: {}", equipment.getId(), equipment.getOwnerId());
        return equipment;
    }

    public List<Equipment> getAvailableEquipment(String category) {
        if (category != null && !category.isEmpty()) {
            return equipmentRepository.findByAvailableTrueAndCategory(category);
        }
        return equipmentRepository.findByAvailableTrue();
    }

    public List<Equipment> getOwnerEquipment(String ownerId) {
        return equipmentRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    public Equipment getEquipmentById(String id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment", "id", id));
    }

    public Equipment updateEquipment(String id, Equipment update) {
        Equipment existing = getEquipmentById(id);
        if (update.getName() != null) existing.setName(update.getName());
        if (update.getDescription() != null) existing.setDescription(update.getDescription());
        if (update.getDailyRateGhes() != null) existing.setDailyRateGhes(update.getDailyRateGhes());
        if (update.getAvailable() != null) existing.setAvailable(update.getAvailable());
        existing.setUpdatedAt(LocalDateTime.now());
        return equipmentRepository.save(existing);
    }

    public RentalBooking bookEquipment(String equipmentId, String renterId, RentalBooking booking) {
        Equipment equipment = getEquipmentById(equipmentId);

        if (!equipment.getAvailable()) {
            throw new BadRequestException("Equipment is not available for booking");
        }

        long days = ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate()) + 1;
        BigDecimal totalAmount = equipment.getDailyRateGhes().multiply(BigDecimal.valueOf(days));

        // Create escrow for rental
        var escrow = escrowService.createEscrow(
                null, totalAmount, renterId, equipment.getOwnerId()
        );

        booking.setEquipmentId(equipmentId);
        booking.setOwnerId(equipment.getOwnerId());
        booking.setRenterId(renterId);
        booking.setTotalAmountGhes(totalAmount);
        booking.setEscrowId(escrow.getId());
        booking.setStatus("PENDING");
        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        booking = rentalBookingRepository.save(booking);

        // Mark equipment as unavailable
        equipment.setAvailable(false);
        equipment.setUpdatedAt(LocalDateTime.now());
        equipmentRepository.save(equipment);

        log.info("Equipment booked: {} by renter: {} for {} days, total: {} GHES",
                equipmentId, renterId, days, totalAmount);
        return booking;
    }

    public List<RentalBooking> getRenterBookings(String renterId) {
        return rentalBookingRepository.findByRenterIdOrderByCreatedAtDesc(renterId);
    }

    public List<RentalBooking> getOwnerBookings(String ownerId) {
        return rentalBookingRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    public RentalBooking approveBooking(String bookingId, String ownerId) {
        RentalBooking booking = rentalBookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("RentalBooking", "id", bookingId));

        if (!booking.getOwnerId().equals(ownerId)) {
            throw new BadRequestException("Only the equipment owner can approve bookings");
        }

        booking.setStatus("APPROVED");
        booking.setUpdatedAt(LocalDateTime.now());
        return rentalBookingRepository.save(booking);
    }
}

