package com.psu.training.api.controller;

import com.psu.training.attendance.domain.Attendance;
import com.psu.training.attendance.AttendanceService;
import com.psu.training.feedback.domain.Feedback;
import com.psu.training.feedback.FeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for generating operational reports.
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final AttendanceService attendanceService;
    private final FeedbackService feedbackService;

    /**
     * Export attendance for a program as CSV.
     */
    @GetMapping("/programs/{programId}/attendance/csv")
    @PreAuthorize("hasRole('TRAINING_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportAttendanceCsv(@PathVariable Long programId) {
        log.info("API: Exporting attendance CSV for program {}", programId);

        List<Attendance> records = attendanceService.getAttendanceByProgram(programId);

        String csv = generateAttendanceCsv(records);
        byte[] csvBytes = csv.getBytes();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attendance_" + programId + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvBytes);
    }

    /**
     * Export feedback for a program as CSV.
     */
    @GetMapping("/programs/{programId}/feedback/csv")
    @PreAuthorize("hasRole('TRAINING_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportFeedbackCsv(@PathVariable Long programId) {
        log.info("API: Exporting feedback CSV for program {}", programId);

        List<Feedback> records = feedbackService.getProgramFeedback(programId);

        String csv = generateFeedbackCsv(records);
        byte[] csvBytes = csv.getBytes();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=feedback_" + programId + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvBytes);
    }

    private String generateAttendanceCsv(List<Attendance> records) {
        StringBuilder sb = new StringBuilder();
        sb.append("Employee ID,Name,Date,Status,Remarks\n");
        for (Attendance record : records) {
            sb.append(escape(record.getEmployeeId())).append(",")
                    .append(escape(record.getName())).append(",")
                    .append(record.getAttendanceDate()).append(",")
                    .append(record.getStatus()).append(",")
                    .append(escape(record.getRemarks())).append("\n");
        }
        return sb.toString();
    }

    private String generateFeedbackCsv(List<Feedback> records) {
        StringBuilder sb = new StringBuilder();
        sb.append("Employee ID,Name,Rating,Comments,Date\n");
        for (Feedback record : records) {
            sb.append(escape(record.getEmployeeId())).append(",")
                    .append(escape(record.getName())).append(",")
                    .append(record.getOverallRating()).append(",")
                    .append(escape(record.getComments())).append(",")
                    .append(record.getSubmittedAt()).append("\n");
        }
        return sb.toString();
    }

    private String escape(String data) {
        if (data == null)
            return "";
        return "\"" + data.replace("\"", "\"\"") + "\"";
    }
}
