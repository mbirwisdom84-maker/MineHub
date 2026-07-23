package com.minehaul.equipment.controller;

import com.minehaul.common.dto.ApiResponse;
import com.minehaul.equipment.model.Equipment;
import com.minehaul.equipment.model.RentalBooking;
import com.minehaul.equipment.service.EquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<Equipment>> createListing(
            @RequestBody Equipment equipment,
            Authentication authentication) {
        equipment.setOwnerId(authentication.getPrincipal().toString());
        Equipment created = equipmentService.createListing(equipment);
        return ResponseEntity.ok(ApiResponse.success("Equipment listed", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Equipment>>> getAvailableEquipment(
            @RequestParam(required = false) String category) {
        List<Equipment> equipmentList = equipmentService.getAvailableEquipment(category);
        return ResponseEntity.ok(ApiResponse.success("Available equipment retrieved", equipmentList));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Equipment>> getEquipment(@PathVariable String id) {
        Equipment equipment = equipmentService.getEquipmentById(id);
        return ResponseEntity.ok(ApiResponse.success("Equipment retrieved", equipment));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Equipment>> updateEquipment(
            @PathVariable String id,
            @RequestBody Equipment update) {
        Equipment updated = equipmentService.updateEquipment(id, update);
        return ResponseEntity.ok(ApiResponse.success("Equipment updated", updated));
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<Equipment>>> getMyEquipment(Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        List<Equipment> equipmentList = equipmentService.getOwnerEquipment(userId);
        return ResponseEntity.ok(ApiResponse.success("Your equipment retrieved", equipmentList));
    }

    @PostMapping("/book")
    public ResponseEntity<ApiResponse<RentalBooking>> bookEquipment(
            @RequestBody RentalBooking booking,
            Authentication authentication) {
        String renterId = authentication.getPrincipal().toString();
        RentalBooking created = equipmentService.bookEquipment(
                booking.getEquipmentId(), renterId, booking);
        return ResponseEntity.ok(ApiResponse.success("Equipment booked with escrow", created));
    }

    @GetMapping("/bookings/mine")
    public ResponseEntity<ApiResponse<List<RentalBooking>>> getMyBookings(Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        List<RentalBooking> bookings = equipmentService.getRenterBookings(userId);
        return ResponseEntity.ok(ApiResponse.success("Your bookings retrieved", bookings));
    }

    @GetMapping("/bookings/requests")
    public ResponseEntity<ApiResponse<List<RentalBooking>>> getBookingRequests(Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        List<RentalBooking> bookings = equipmentService.getOwnerBookings(userId);
        return ResponseEntity.ok(ApiResponse.success("Booking requests retrieved", bookings));
    }

    @PostMapping("/bookings/{id}/approve")
    public ResponseEntity<ApiResponse<RentalBooking>> approveBooking(
            @PathVariable String id,
            Authentication authentication) {
        String ownerId = authentication.getPrincipal().toString();
        RentalBooking booking = equipmentService.approveBooking(id, ownerId);
        return ResponseEntity.ok(ApiResponse.success("Booking approved", booking));
    }
}

