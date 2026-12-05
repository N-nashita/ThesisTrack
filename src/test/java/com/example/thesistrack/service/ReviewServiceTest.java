package com.example.thesistrack.service;

import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock SubmissionRepository submissionRepository;
    @Mock EvaluationRepository evaluationRepository;
    @Mock MilestoneRepository milestoneRepository;
    @InjectMocks ReviewService service;

    Milestone milestone;
    Submission submission;

    @BeforeEach
    void setUp() {
        User sup = User.builder().id(2L).email("t@x.com").build();
        Thesis thesis = Thesis.builder().id(1L).supervisor(sup).build();
        milestone = Milestone.builder().id(10L).thesis(thesis).title("M")
                .deadline(LocalDate.now()).totalMarks(20).status(MilestoneStatus.SUBMITTED).build();
        submission = Submission.builder().id(100L).milestone(milestone).version(1).build();
    }

    @Test
    void review_approve_setsMilestoneApproved() {
        when(submissionRepository.findById(100L)).thenReturn(Optional.of(submission));
        when(submissionRepository.findFirstByMilestoneIdOrderByVersionDesc(10L)).thenReturn(Optional.of(submission));
        when(evaluationRepository.findBySubmissionId(100L)).thenReturn(Optional.empty());

        service.review(100L, "t@x.com", Remark.GOOD, "well done", 16, true);

        assertEquals(MilestoneStatus.APPROVED, milestone.getStatus());
        verify(evaluationRepository).save(any(Evaluation.class));
    }

    @Test
    void review_marksAboveMaximum_isRejected() {
        when(submissionRepository.findById(100L)).thenReturn(Optional.of(submission));
        when(submissionRepository.findFirstByMilestoneIdOrderByVersionDesc(10L)).thenReturn(Optional.of(submission));

        assertThrows(BusinessRuleException.class,
                () -> service.review(100L, "t@x.com", Remark.GOOD, "ok", 25, true));
        verify(evaluationRepository, never()).save(any());
    }
}