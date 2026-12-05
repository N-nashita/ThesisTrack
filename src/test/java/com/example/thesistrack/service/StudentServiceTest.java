package com.example.thesistrack.service;

import com.example.thesistrack.dto.StudentViews.StudentView;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock ThesisRepository thesisRepository;
    @Mock SupervisorProfileRepository supervisorProfileRepository;
    @Mock MeetingRepository meetingRepository;
    @Mock MilestoneRepository milestoneRepository;
    @Mock SubmissionRepository submissionRepository;
    @Mock EvaluationRepository evaluationRepository;
    @Mock FinalResultRepository finalResultRepository;
    @InjectMocks StudentService service;

    @Test
    void dashboard_withoutThesis_returnsNull() {
        when(thesisRepository.findByStudentEmail("s@x.com")).thenReturn(Optional.empty());

        assertNull(service.dashboard("s@x.com"));
    }

    @Test
    void dashboard_calculatesProgressFromApprovedMilestones() {
        User sup = User.builder().id(2L).name("Sup").build();
        Thesis thesis = Thesis.builder().id(1L).supervisor(sup).title("T").build();
        Milestone done = Milestone.builder().id(10L).thesis(thesis).title("A").deadline(LocalDate.now())
                .totalMarks(20).status(MilestoneStatus.APPROVED).build();
        Milestone todo = Milestone.builder().id(11L).thesis(thesis).title("B").deadline(LocalDate.now())
                .totalMarks(20).status(MilestoneStatus.PENDING).build();

        when(thesisRepository.findByStudentEmail("s@x.com")).thenReturn(Optional.of(thesis));
        when(supervisorProfileRepository.findByUserId(2L)).thenReturn(Optional.empty());
        when(meetingRepository.findByThesisId(1L)).thenReturn(Optional.empty());
        when(milestoneRepository.findByThesisIdOrderByDeadlineAsc(1L)).thenReturn(List.of(done, todo));
        when(submissionRepository.findByMilestoneIdOrderByVersionDesc(10L)).thenReturn(List.of());
        when(submissionRepository.findByMilestoneIdOrderByVersionDesc(11L)).thenReturn(List.of());
        when(finalResultRepository.findByThesisId(1L)).thenReturn(Optional.empty());

        StudentView v = service.dashboard("s@x.com");

        assertEquals(50, v.progress());
        assertEquals(1, v.completed());
        assertEquals(1, v.pending());
    }
}