package com.example.thesistrack.service;

import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock MilestoneRepository milestoneRepository;
    @Mock SubmissionRepository submissionRepository;
    @InjectMocks SubmissionService service;

    Milestone milestone;

    @BeforeEach
    void setUp(@TempDir Path tmp) {
        ReflectionTestUtils.setField(service, "uploadDir", tmp.toString());
        User student = User.builder().id(1L).email("s@x.com").build();
        Thesis thesis = Thesis.builder().id(1L).student(student).build();
        milestone = Milestone.builder().id(10L).thesis(thesis).title("M")
                .deadline(LocalDate.now()).totalMarks(20).build();
    }

    private MockMultipartFile file(String name) {
        return new MockMultipartFile("file", name, "application/pdf", "data".getBytes());
    }

    @Test
    void submit_validPdf_marksMilestoneSubmitted() {
        when(milestoneRepository.findById(10L)).thenReturn(Optional.of(milestone));
        when(submissionRepository.countByMilestoneId(10L)).thenReturn(0L);
        when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Submission s = service.submit(10L, "s@x.com", file("report.pdf"));

        assertEquals(1, s.getVersion());
        assertEquals(MilestoneStatus.SUBMITTED, milestone.getStatus());
    }

    @Test
    void submit_forAnotherStudentsMilestone_isDenied() {
        when(milestoneRepository.findById(10L)).thenReturn(Optional.of(milestone));

        assertThrows(AccessDeniedException.class, () -> service.submit(10L, "other@x.com", file("r.pdf")));
    }

    @Test
    void submit_wrongFileType_isRejected() {
        when(milestoneRepository.findById(10L)).thenReturn(Optional.of(milestone));

        assertThrows(BusinessRuleException.class, () -> service.submit(10L, "s@x.com", file("virus.exe")));
        verify(submissionRepository, never()).save(any());
    }

    @Test
    void submit_whenAlreadyApproved_isRejected() {
        milestone.setStatus(MilestoneStatus.APPROVED);
        when(milestoneRepository.findById(10L)).thenReturn(Optional.of(milestone));

        assertThrows(BusinessRuleException.class, () -> service.submit(10L, "s@x.com", file("r.pdf")));
    }
}