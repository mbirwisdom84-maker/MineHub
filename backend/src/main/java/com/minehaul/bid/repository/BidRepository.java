package com.minehaul.bid.repository;

import com.minehaul.bid.model.Bid;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidRepository extends MongoRepository<Bid, String> {
    List<Bid> findByJobIdOrderByAmountGhesAsc(String jobId);
    List<Bid> findByHaulerIdOrderByCreatedAtDesc(String haulerId);
    Optional<Bid> findByJobIdAndHaulerId(String jobId, String haulerId);
    long countByJobId(String jobId);
    long countByHaulerId(String haulerId);
}

