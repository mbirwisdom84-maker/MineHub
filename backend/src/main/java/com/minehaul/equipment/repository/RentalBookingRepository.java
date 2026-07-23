package com.minehaul.equipment.repository;

import com.minehaul.equipment.model.RentalBooking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalBookingRepository extends MongoRepository<RentalBooking, String> {
    List<RentalBooking> findByRenterIdOrderByCreatedAtDesc(String renterId);
    List<RentalBooking> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
    List<RentalBooking> findByEquipmentIdOrderByCreatedAtDesc(String equipmentId);
    long countByEquipmentIdAndStatus(String equipmentId, String status);
}

