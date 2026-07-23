package com.minehaul.equipment.repository;

import com.minehaul.equipment.model.Equipment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends MongoRepository<Equipment, String> {
    List<Equipment> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
    List<Equipment> findByCategory(String category);
    List<Equipment> findByAvailableTrue();
    List<Equipment> findByAvailableTrueAndCategory(String category);
}

