package com.minehaul.job.repository;

import com.minehaul.job.model.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends MongoRepository<Job, String> {

    Page<Job> findByMinerIdOrderByCreatedAtDesc(String minerId, Pageable pageable);

    Page<Job> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    @Query("{ 'pickupLocation': { $nearSphere: { $geometry: { type: 'Point', coordinates: [?0, ?1] }, $maxDistance: ?2 } }, 'status': { $in: ?3 } }")
    List<Job> findNearbyJobs(double lng, double lat, double maxDistance, List<String> statuses);

    Page<Job> findByStatusInOrderByCreatedAtDesc(List<String> statuses, Pageable pageable);

    long countByStatus(String status);

    long countByMinerId(String minerId);
}

