package com.example.thesistrack.dto;

import com.example.thesistrack.model.*;
import java.time.LocalDateTime;
import java.util.List;

/** Student er jonno: ekhane kono numerical marks nai (ichche kore). */
public final class StudentViews {
    private StudentViews() {}

    public record StudentSubmissionRow(int version, LocalDateTime submittedAt, String fileName,
                                       String remarks, String comments, String reviewStatus) {}
    public record StudentMilestoneRow(Milestone milestone, List<StudentSubmissionRow> history,
                                      Long latestSubmissionId, boolean canSubmit) {}
    public record StudentView(Thesis thesis, String supervisorInterest, Meeting meeting,
                              List<StudentMilestoneRow> milestones, int total, int completed,
                              int pending, int progress, FinalResult result) {}
}