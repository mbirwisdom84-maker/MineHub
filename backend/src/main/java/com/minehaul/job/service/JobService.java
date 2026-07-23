package com.minehaul.job.service;

import com.minehaul.auth.model.User;
import com.minehaul.auth.repository.UserRepository;
import com.minehaul.common.exception.BadRequestException;
import com.minehaul.common.exception.ResourceNotFoundException;
import com.minehaul.job.dto.JobRequest;
import com.minehaul.job.dto.JobResponse;
import com.minehaul.job.model.Job;
import com.minehaul.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobResponse createJob(JobRequest request, String userId) {
        User miner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!miner.getRole().equals("MINER")) {
            throw new BadRequestException("Only miners can create jobs");
        }

        GeoJsonPoint pickupPoint = new GeoJsonPoint(request.getPickupLng(), request.getPickupLat());
        GeoJsonPoint dropoffPoint = null;
        if (request.getDropoffLat() != null && request.getDropoffLng() != null) {
            dropoffPoint = new GeoJsonPoint(request.getDropoffLng(), request.getDropoffLat());
        }

        Job job = Job.builder()
                .minerId(userId)
                .minerPhone(miner.getPhone())
                .pickupAddress(request.getPickupAddress())
                .pickupLocation(pickupPoint)
                .dropoffAddress(request.getDropoffAddress())
                .dropoffLocation(dropoffPoint)
                .cargoType(request.getCargoType())
                .cargoDescription(request.getCargoDescription())
                .weight(request.getWeight())
                .offeredPrice(request.getOfferedPrice())
                .status("OPEN")
                .preferredVehicleType(request.getPreferredVehicleType())
                .bidCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .preferredPickupTime(request.getPreferredPickupTime())
                .requiresVoiceNote(request.getRequiresVoiceNote() != null && request.getRequiresVoiceNote())
                .notes(request.getNotes())
                .build();

        job = jobRepository.save(job);
        log.info("Job created: {} by miner: {}", job.getId(), userId);
        return mapToResponse(job);
    }

    public Page<JobResponse> getNearbyJobs(double lat, double lng, double radiusKm, int page, int size) {
        double maxDistance = radiusKm * 1000; // Convert to meters
        List<String> statuses = List.of("OPEN", "BIDDING");
        List<Job> jobs = jobRepository.findNearbyJobs(lng, lat, maxDistance, statuses);

        // Manual pagination for the results
        int start = page * size;
        int end = Math.min(start + size, jobs.size());
        if (start >= jobs.size()) {
            return new PageImpl<>(List.of(), PageRequest.of(page, size), jobs.size());
        }

        List<JobResponse> responses = jobs.subList(start, end)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(responses, PageRequest.of(page, size), jobs.size());
    }

    public Page<JobResponse> getJobsByMiner(String minerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return jobRepository.findByMinerIdOrderByCreatedAtDesc(minerId, pageable)
                .map(this::mapToResponse);
    }

    public Page<JobResponse> getAllOpenJobs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<String> statuses = List.of("OPEN", "BIDDING");
        return jobRepository.findByStatusInOrderByCreatedAtDesc(statuses, pageable)
                .map(this::mapToResponse);
    }

    public JobResponse getJobById(String jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));
        return mapToResponse(job);
    }

    public JobResponse updateJobStatus(String jobId, String status, String userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        if (!job.getMinerId().equals(userId)) {
            throw new BadRequestException("Only the job creator can update the job");
        }

        job.setStatus(status);
        job.setUpdatedAt(LocalDateTime.now());
        job = jobRepository.save(job);
        return mapToResponse(job);
    }

    public void incrementBidCount(String jobId) {
        jobRepository.findById(jobId).ifPresent(job -> {
            job.setBidCount(job.getBidCount() + 1);
            jobRepository.save(job);
        });
    }

    public JobResponse mapToResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .minerId(job.getMinerId())
                .minerPhone(job.getMinerPhone())
                .pickupAddress(job.getPickupAddress())
                .pickupLat(job.getPickupLocation() != null ? job.getPickupLocation().getY() : null)
                .pickupLng(job.getPickupLocation() != null ? job.getPickupLocation().getX() : null)
                .dropoffAddress(job.getDropoffAddress())
                .dropoffLat(job.getDropoffLocation() != null ? job.getDropoffLocation().getY() : null)
                .dropoffLng(job.getDropoffLocation() != null ? job.getDropoffLocation().getX() : null)
                .cargoType(job.getCargoType())
                .cargoDescription(job.getCargoDescription())
                .weight(job.getWeight())
                .offeredPrice(job.getOfferedPrice())
                .status(job.getStatus())
                .preferredVehicleType(job.getPreferredVehicleType())
                .bidCount(job.getBidCount())
                .createdAt(job.getCreatedAt())
                .preferredPickupTime(job.getPreferredPickupTime())
                .voiceNoteUrl(job.getVoiceNoteUrl())
                .notes(job.getNotes())
                .build();
    }
}

