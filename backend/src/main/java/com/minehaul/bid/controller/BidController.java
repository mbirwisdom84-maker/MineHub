package com.minehaul.bid.controller;

import com.minehaul.bid.dto.BidRequest;
import com.minehaul.bid.dto.BidResponse;
import com.minehaul.bid.service.BidService;
import com.minehaul.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    @PostMapping("/jobs/{jobId}/bids")
    public ResponseEntity<ApiResponse<BidResponse>> placeBid(
            @PathVariable String jobId,
            @Valid @RequestBody BidRequest request,
            Authentication authentication) {
        String haulerId = authentication.getPrincipal().toString();
        request.setJobId(jobId);
        BidResponse response = bidService.placeBid(request, haulerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Bid placed successfully", response));
    }

    @GetMapping("/jobs/{jobId}/bids")
    public ResponseEntity<ApiResponse<List<BidResponse>>> getJobBids(@PathVariable String jobId) {
        List<BidResponse> bids = bidService.getBidsForJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Bids retrieved successfully", bids));
    }

    @PostMapping("/bids/{bidId}/accept")
    public ResponseEntity<ApiResponse<BidResponse>> acceptBid(
            @PathVariable String bidId,
            Authentication authentication) {
        String minerId = authentication.getPrincipal().toString();
        BidResponse response = bidService.acceptBid(bidId, minerId);
        return ResponseEntity.ok(ApiResponse.success("Bid accepted. Contract created.", response));
    }

    @GetMapping("/bids/mine")
    public ResponseEntity<ApiResponse<List<BidResponse>>> getMyBids(Authentication authentication) {
        String haulerId = authentication.getPrincipal().toString();
        List<BidResponse> bids = bidService.getMyBids(haulerId);
        return ResponseEntity.ok(ApiResponse.success("Your bids retrieved successfully", bids));
    }
}

