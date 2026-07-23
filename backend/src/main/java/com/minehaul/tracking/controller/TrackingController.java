package com.minehaul.tracking.controller;

import com.minehaul.common.dto.ApiResponse;
import com.minehaul.tracking.model.LocationPoint;
import com.minehaul.tracking.model.TripSession;
import com.minehaul.tracking.service.TrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping("/{contractId}/start")
    public ResponseEntity<ApiResponse<TripSession>> startTrip(
            @PathVariable String contractId,
            @RequestBody Map<String, Double> startLocation,
            Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        // minerId would be fetched from contract
        TripSession session = trackingService.startTrip(
                contractId, userId, null,
                startLocation.get("lat"), startLocation.get("lng"));
        return ResponseEntity.ok(ApiResponse.success("Trip started", session));
    }

    @PostMapping("/{contractId}/locations")
    public ResponseEntity<ApiResponse<LocationPoint>> addLocation(
            @PathVariable String contractId,
            @RequestBody Map<String, Double> locationData) {
        TripSession session = trackingService.getTripByContractId(contractId);
        LocationPoint point = trackingService.addLocationPoint(
                session.getId(),
                locationData.get("lat"),
                locationData.get("lng"),
                locationData.get("speed"),
                locationData.get("heading"),
                locationData.get("accuracy"));
        return ResponseEntity.ok(ApiResponse.success("Location recorded", point));
    }

    @GetMapping("/{contractId}/locations")
    public ResponseEntity<ApiResponse<List<LocationPoint>>> getTripLocations(
            @PathVariable String contractId) {
        TripSession session = trackingService.getTripByContractId(contractId);
        List<LocationPoint> points = trackingService.getTripRoute(session.getId());
        return ResponseEntity.ok(ApiResponse.success("Route retrieved", points));
    }

    @PostMapping("/{contractId}/end")
    public ResponseEntity<ApiResponse<TripSession>> endTrip(@PathVariable String contractId) {
        TripSession session = trackingService.endTrip(contractId);
        return ResponseEntity.ok(ApiResponse.success("Trip ended", session));
    }

    @GetMapping("/{contractId}/sharelink")
    public ResponseEntity<ApiResponse<String>> getShareLink(@PathVariable String contractId) {
        String shareLink = trackingService.getShareLink(contractId);
        return ResponseEntity.ok(ApiResponse.success("Share link generated", shareLink));
    }
}

