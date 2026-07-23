package com.minehaul.tracking.service;

import com.minehaul.common.exception.ResourceNotFoundException;
import com.minehaul.tracking.model.LocationPoint;
import com.minehaul.tracking.model.TripSession;
import com.minehaul.tracking.repository.LocationPointRepository;
import com.minehaul.tracking.repository.TripSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    private final TripSessionRepository tripSessionRepository;
    private final LocationPointRepository locationPointRepository;

    public TripSession startTrip(String contractId, String haulerId, String minerId,
                                  Double startLat, Double startLng) {
        String shareLink = UUID.randomUUID().toString().substring(0, 16);

        TripSession session = TripSession.builder()
                .contractId(contractId)
                .haulerId(haulerId)
                .minerId(minerId)
                .status("ACTIVE")
                .startTime(LocalDateTime.now())
                .shareLink(shareLink)
                .startLat(startLat)
                .startLng(startLng)
                .totalDistanceKm(0.0)
                .createdAt(LocalDateTime.now())
                .build();

        session = tripSessionRepository.save(session);
        log.info("Trip started: {} for contract: {}", session.getId(), contractId);
        return session;
    }

    public LocationPoint addLocationPoint(String tripSessionId, Double lat, Double lng,
                                           Double speed, Double heading, Double accuracy) {
        TripSession session = tripSessionRepository.findById(tripSessionId)
                .orElseThrow(() -> new ResourceNotFoundException("TripSession", "id", tripSessionId));

        LocationPoint point = LocationPoint.builder()
                .tripSessionId(tripSessionId)
                .location(new GeoJsonPoint(lng, lat))
                .speed(speed)
                .heading(heading)
                .accuracy(accuracy)
                .recordedAt(LocalDateTime.now())
                .build();

        point = locationPointRepository.save(point);

        // Update trip session with latest location
        session.setEndLat(lat);
        session.setEndLng(lng);
        tripSessionRepository.save(session);

        return point;
    }

    public TripSession endTrip(String contractId) {
        TripSession session = tripSessionRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("TripSession", "contractId", contractId));

        session.setStatus("COMPLETED");
        session.setEndTime(LocalDateTime.now());

        // Calculate approximate distance (simplified)
        if (session.getStartLat() != null && session.getEndLat() != null) {
            double distance = calculateDistance(
                    session.getStartLat(), session.getStartLng(),
                    session.getEndLat(), session.getEndLng()
            );
            session.setTotalDistanceKm(distance);
        }

        session = tripSessionRepository.save(session);
        log.info("Trip ended: {} for contract: {}", session.getId(), contractId);
        return session;
    }

    public List<LocationPoint> getTripRoute(String tripSessionId) {
        return locationPointRepository.findByTripSessionIdOrderByRecordedAtAsc(tripSessionId);
    }

    public TripSession getTripByContractId(String contractId) {
        return tripSessionRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("TripSession", "contractId", contractId));
    }

    public String getShareLink(String contractId) {
        TripSession session = getTripByContractId(contractId);
        return session.getShareLink();
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // Haversine formula
        double R = 6371; // Earth's radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}

