package com.minehaul.tracking.repository;

import com.minehaul.tracking.model.LocationPoint;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LocationPointRepository extends MongoRepository<LocationPoint, String> {
    List<LocationPoint> findByTripSessionIdOrderByRecordedAtAsc(String tripSessionId);
    List<LocationPoint> findByTripSessionIdAndRecordedAtBetween(
            String tripSessionId, LocalDateTime start, LocalDateTime end);
    long countByTripSessionId(String tripSessionId);
}

