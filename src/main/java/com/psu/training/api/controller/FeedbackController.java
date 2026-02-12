package com.psu.training.api.controller;

import com.psu.training.feedback.FeedbackService;
import com.psu.training.feedback.FeedbackService.EligibleEmployee;
import com.psu.training.feedback.FeedbackService.FeedbackRequest;
import com.psu.training.feedback.FeedbackService.FeedbackStats;
import com.psu.training.feedback.domain.Feedback;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for feedback management.
 */
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@Slf4j
public class FeedbackController {

    private final FeedbackService feedbackService;

    /**
     * Submit feedback
     * POST /api/feedback
     */
    @PostMapping
    public ResponseEntity<Feedback> submitFeedback(@RequestBody FeedbackRequest request) {
        log.info("API: Submitting feedback for employee {} in program {}",
                request.employeeId(), request.programId());

        Feedback feedback = feedbackService.submitFeedback(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(feedback);
    }

    /**
     * Get program feedback
     * GET /api/feedback/program/{programId}
     */
    @GetMapping("/program/{programId}")
    public ResponseEntity<List<Feedback>> getProgramFeedback(@PathVariable Long programId) {
        log.debug("API: Fetching feedback for program {}", programId);
        List<Feedback> feedback = feedbackService.getProgramFeedback(programId);
        return ResponseEntity.ok(feedback);
    }

    /**
     * Get feedback statistics
     * GET /api/feedback/program/{programId}/stats
     */
    @GetMapping("/program/{programId}/stats")
    public ResponseEntity<FeedbackStats> getFeedbackStats(@PathVariable Long programId) {
        log.debug("API: Fetching feedback stats for program {}", programId);
        FeedbackStats stats = feedbackService.getFeedbackStats(programId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Get eligible employees (attended but no feedback)
     * GET /api/feedback/program/{programId}/eligible
     */
    @GetMapping("/program/{programId}/eligible")
    public ResponseEntity<List<EligibleEmployee>> getEligibleEmployees(@PathVariable Long programId) {
        log.debug("API: Fetching eligible employees for program {}", programId);
        List<EligibleEmployee> employees = feedbackService.getEligibleEmployees(programId);
        return ResponseEntity.ok(employees);
    }
}
