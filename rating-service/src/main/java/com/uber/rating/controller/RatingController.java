package com.uber.rating.controller;

import com.uber.rating.dto.*;
import com.uber.rating.entity.Rating;
import com.uber.rating.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@Slf4j
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<RatingResponse> submitRating(@Valid @RequestBody SubmitRatingRequest request) {
        log.info("Received rating submission request for trip: {}", request.getTripId());
        try {
            RatingResponse response = ratingService.submitRating(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Invalid rating submission: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Error submitting rating", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<RatingResponse> getRatingByTrip(@PathVariable Long tripId) {
        log.info("Fetching rating for trip: {}", tripId);
        return ratingService.getRatingByTrip(tripId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<RatingResponse>> getRatingsForUser(
            @PathVariable Long userId,
            @RequestParam Rating.UserType userType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        log.info("Fetching ratings for user: {} of type: {}", userId, userType);

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<RatingResponse> ratings = ratingService.getRatingsForUser(userId, userType, pageable);
        return ResponseEntity.ok(ratings);
    }

    @GetMapping("/aggregated/{userId}")
    public ResponseEntity<AggregatedRatingDTO> getAggregatedRating(
            @PathVariable Long userId,
            @RequestParam Rating.UserType userType) {

        log.info("Fetching aggregated rating for user: {} of type: {}", userId, userType);
        return ratingService.getAggregatedRating(userId, userType)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}/statistics")
    public ResponseEntity<RatingStatistics> getDetailedStatistics(
            @PathVariable Long userId,
            @RequestParam Rating.UserType userType) {

        log.info("Fetching detailed statistics for user: {} of type: {}", userId, userType);
        RatingStatistics statistics = ratingService.calculateDetailedStats(userId, userType);
        return ResponseEntity.ok(statistics);
    }

    @PostMapping("/{id}/flag")
    public ResponseEntity<RatingResponse> flagRating(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {

        log.info("Flagging rating: {}", id);
        String flagReason = payload.get("flagReason");

        if (flagReason == null || flagReason.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            RatingResponse response = ratingService.flagRating(id, flagReason);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error flagging rating: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/helpful")
    public ResponseEntity<RatingResponse> markAsHelpful(@PathVariable Long id) {
        log.info("Marking rating as helpful: {}", id);
        try {
            RatingResponse response = ratingService.markAsHelpful(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error marking rating as helpful: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/top-drivers")
    public ResponseEntity<Page<AggregatedRatingDTO>> getTopRatedDrivers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Fetching top rated drivers, page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<AggregatedRatingDTO> topDrivers = ratingService.getTopRatedDrivers(pageable);
        return ResponseEntity.ok(topDrivers);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "rating-service"));
    }
}
