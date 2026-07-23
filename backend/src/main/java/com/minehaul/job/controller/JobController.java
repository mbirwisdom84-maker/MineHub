package com.minehaul.job.controller;

import com.minehaul.common.dto.ApiResponse;
import com.minehaul.job.dto.JobRequest;
import com.minehaul.job.dto.JobResponse;
import com.minehaul.job.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            @Valid @RequestBody JobRequest request,
            Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        JobResponse response = jobService.createJob(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Job created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<JobResponse>>> getJobs(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false, defaultValue = "10") Double radius,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<JobResponse> jobs;
        if (lat != null && lng != null) {
            jobs = jobService.getNearbyJobs(lat, lng, radius, page, size);
        } else {
            jobs = jobService.getAllOpenJobs(page, size);
        }
        return ResponseEntity.ok(ApiResponse.success("Jobs retrieved successfully", jobs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponse>> getJob(@PathVariable String id) {
        JobResponse response = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success("Job retrieved successfully", response));
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<Page<JobResponse>>> getMyJobs(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String userId = authentication.getPrincipal().toString();
        Page<JobResponse> jobs = jobService.getJobsByMiner(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Your jobs retrieved successfully", jobs));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<JobResponse>> updateJobStatus(
            @PathVariable String id,
            @RequestParam String status,
            Authentication authentication) {
        String userId = authentication.getPrincipal().toString();
        JobResponse response = jobService.updateJobStatus(id, status.toUpperCase(), userId);
        return ResponseEntity.ok(ApiResponse.success("Job status updated", response));
    }
}

