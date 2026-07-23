package com.minehaul.tracking.repository;

import com.minehaul.tracking.model.TripSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripSessionRepository extends MongoRepository<TripSession, String> {
    Optional<TripSession> findByContractId(String contractId);
    List<TripSession> findByHaulerIdOrderByCreatedAtDesc(String haulerId);
    List<TripSession> findByMinerIdOrderByCreatedAtDesc(String minerId);
}

