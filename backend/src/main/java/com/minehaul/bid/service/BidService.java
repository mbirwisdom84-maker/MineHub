package com.minehaul.bid.service;

import com.minehaul.auth.model.User;
import com.minehaul.auth.repository.UserRepository;
import com.minehaul.bid.dto.BidRequest;
import com.minehaul.bid.dto.BidResponse;
import com.minehaul.bid.model.Bid;
import com.minehaul.bid.repository.BidRepository;
import com.minehaul.common.exception.BadRequestException;
import com.minehaul.common.exception.ResourceNotFoundException;
import com.minehaul.contract.event.ContractAcceptedEvent;
import com.minehaul.job.model.Job;
import com.minehaul.job.repository.JobRepository;
import com.minehaul.job.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BidService {

    private final BidRepository bidRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobService jobService;
    private final ApplicationEventPublisher eventPublisher;

    public BidResponse placeBid(BidRequest request, String haulerId) {
        User hauler = userRepository.findById(haulerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", haulerId));

        if (!hauler.getRole().equals("HAULER")) {
            throw new BadRequestException("Only haulers can place bids");
        }

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", request.getJobId()));

        if (!job.getStatus().equals("OPEN") && !job.getStatus().equals("BIDDING")) {
            throw new BadRequestException("Job is not accepting bids");
        }

        if (job.getMinerId().equals(haulerId)) {
            throw new BadRequestException("You cannot bid on your own job");
        }

        // Check if hauler already bid on this job
        if (bidRepository.findByJobIdAndHaulerId(request.getJobId(), haulerId).isPresent()) {
            throw new BadRequestException("You have already placed a bid on this job");
        }

        Bid bid = Bid.builder()
                .jobId(request.getJobId())
                .haulerId(haulerId)
                .haulerPhone(hauler.getPhone())
                .haulerName(hauler.getDisplayName())
                .amountGhes(request.getAmountGhes())
                .message(request.getMessage())
                .status("PENDING")
                .isWinning(false)
                .createdAt(LocalDateTime.now())
                .build();

        bid = bidRepository.save(bid);

        // Update job status to BIDDING and increment bid count
        if (job.getStatus().equals("OPEN")) {
            job.setStatus("BIDDING");
        }
        job.setBidCount(job.getBidCount() + 1);
        jobRepository.save(job);

        log.info("Bid placed: {} on job: {} by hauler: {}", bid.getId(), request.getJobId(), haulerId);
        return mapToResponse(bid);
    }

    @Transactional
    public BidResponse acceptBid(String bidId, String minerId) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new ResourceNotFoundException("Bid", "id", bidId));

        Job job = jobRepository.findById(bid.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", bid.getJobId()));

        if (!job.getMinerId().equals(minerId)) {
            throw new BadRequestException("Only the job owner can accept bids");
        }

        if (!bid.getStatus().equals("PENDING")) {
            throw new BadRequestException("Bid is no longer available");
        }

        // Accept this bid, reject all others
        bid.setStatus("ACCEPTED");
        bid.setIsWinning(true);
        bid.setUpdatedAt(LocalDateTime.now());
        bidRepository.save(bid);

        // Reject other bids
        List<Bid> otherBids = bidRepository.findByJobIdOrderByAmountGhesAsc(bid.getJobId());
        otherBids.stream()
                .filter(b -> !b.getId().equals(bidId))
                .forEach(b -> {
                    b.setStatus("REJECTED");
                    b.setUpdatedAt(LocalDateTime.now());
                    bidRepository.save(b);
                });

        // Update job status
        job.setStatus("ASSIGNED");
        jobRepository.save(job);

        // Publish event for contract creation
        eventPublisher.publishEvent(new ContractAcceptedEvent(this, job.getId(), bid.getHaulerId(), minerId, bid.getAmountGhes()));

        log.info("Bid accepted: {} for job: {}", bidId, job.getId());
        return mapToResponse(bid);
    }

    public List<BidResponse> getBidsForJob(String jobId) {
        List<Bid> bids = bidRepository.findByJobIdOrderByAmountGhesAsc(jobId);
        return bids.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<BidResponse> getMyBids(String haulerId) {
        List<Bid> bids = bidRepository.findByHaulerIdOrderByCreatedAtDesc(haulerId);
        return bids.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private BidResponse mapToResponse(Bid bid) {
        return BidResponse.builder()
                .id(bid.getId())
                .jobId(bid.getJobId())
                .haulerId(bid.getHaulerId())
                .haulerPhone(bid.getHaulerPhone())
                .haulerName(bid.getHaulerName())
                .amountGhes(bid.getAmountGhes())
                .message(bid.getMessage())
                .status(bid.getStatus())
                .isWinning(bid.getIsWinning())
                .createdAt(bid.getCreatedAt())
                .build();
    }
}

