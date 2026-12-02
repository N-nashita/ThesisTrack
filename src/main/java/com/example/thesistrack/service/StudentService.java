package com.example.thesistrack.service;

import com.example.thesistrack.dto.StudentViews.*;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final ThesisRepository thesisRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;
    private final MeetingRepository meetingRepository;
    private final MilestoneRepository milestoneRepository;
    private final SubmissionRepository submissionRepository;
    private final EvaluationRepository evaluationRepository;
    private final FinalResultRepository finalResultRepository;

    /** Supervisor assign na hole null return kore. */
    public StudentView dashboard(String studentEmail) {
        Thesis thesis = thesisRepository.findByStudentEmail(studentEmail).orElse(null);
        if (thesis == null) return null;

        String interest = supervisorProfileRepository.findByUserId(thesis.getSupervisor().getId())
                .map(SupervisorProfile::getResearchInterest).orElse("-");
        Meeting meeting = meetingRepository.findByThesisId(thesis.getId()).orElse(null);

        List<StudentMilestoneRow> rows = milestoneRepository.findByThesisIdOrderByDeadlineAsc(thesis.getId()).stream()
                .map(m -> {
                    List<Submission> subs = submissionRepository.findByMilestoneIdOrderByVersionDesc(m.getId());
                    List<StudentSubmissionRow> history = subs.stream().map(s -> {
                        Evaluation e = evaluationRepository.findBySubmissionId(s.getId()).orElse(null);
                        return new StudentSubmissionRow(s.getVersion(), s.getSubmittedAt(), s.getOriginalName(),
                                e == null ? null : e.getRemarks().label(),
                                e == null ? null : e.getComments(),
                                e == null ? null : e.getReviewStatus().label());
                    }).toList();
                    boolean canSubmit = m.getStatus().canSubmit();   // State pattern
                    Long latestId = subs.isEmpty() ? null : subs.get(0).getId();
                    return new StudentMilestoneRow(m, history, latestId, canSubmit);
                }).toList();

        int total = rows.size();
        int completed = (int) rows.stream().filter(r -> r.milestone().getStatus() == MilestoneStatus.APPROVED).count();
        int progress = total == 0 ? 0 : completed * 100 / total;
        FinalResult result = finalResultRepository.findByThesisId(thesis.getId()).orElse(null);

        return new StudentView(thesis, interest, meeting, rows, total, completed, total - completed, progress, result);
    }
}