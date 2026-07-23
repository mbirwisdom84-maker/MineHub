package com.minehaul.contract.repository;

import com.minehaul.contract.model.Contract;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContractRepository extends MongoRepository<Contract, String> {
    Optional<Contract> findByJobId(String jobId);
    List<Contract> findByHaulerIdOrderByCreatedAtDesc(String haulerId);
    List<Contract> findByMinerIdOrderByCreatedAtDesc(String minerId);
    long countByStatus(String status);
}

