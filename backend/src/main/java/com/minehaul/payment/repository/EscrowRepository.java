package com.minehaul.payment.repository;

import com.minehaul.payment.model.EscrowTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EscrowRepository extends MongoRepository<EscrowTransaction, String> {
    Optional<EscrowTransaction> findByContractId(String contractId);
    long countByStatus(String status);
}

