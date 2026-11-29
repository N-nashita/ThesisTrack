package com.example.thesistrack.service;

import com.example.thesistrack.dto.ResultViews.*;
import com.example.thesistrack.exception.BusinessRuleException;
import com.example.thesistrack.exception.ResourceNotFoundException;
import com.example.thesistrack.grading.GradeStrategy;
import com.example.thesistrack.model.*;
import com.example.thesistrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResultService {

    private final ThesisRepository thesisRepository;
    private final MilestoneRepository milestoneRepository;
    private final EvaluationRepository evaluationRepository;
    private final FinalResultRepository finalResultRepository;
    private final GradeStrategy gradeStrategy;

    public List<ResultView> all() {
        return thesisRepository.findAll().stream().map(this::view).toList();
    }

    public ResultView view(Thesis thesis) {
        List<Milestone> milestones = milestoneRepository.findByThesisIdOrderByDeadlineAsc(thesis.getId());
        List<MarkRow> rows = milestones.stream()
                .map(m -> new MarkRow(m.getTitle(), latestMarks(m), m.getTotalMarks(), m.getStatus()))
                .toList();
        int total = milestones.stream().mapToInt(Milestone::getTotalMarks).sum();
        int obtained = rows.stream().mapToInt(r -> r.marks() == null ? 0 : r.marks()).sum();
        boolean ready = !milestones.isEmpty()
                && milestones.stream().allMatch(m -> m.getStatus() == MilestoneStatus.APPROVED);
        double percentage = total == 0 ? 0 : Math.round(obtained * 10000.0 / total) / 100.0;
        FinalResult saved = finalResultRepository.findByThesisId(thesis.getId()).orElse(null);
        return new ResultView(thesis, rows, obtained, total, percentage, ready, saved);
    }

    @Transactional
    public FinalResult generate(Long thesisId) {
        Thesis thesis = thesisRepository.findById(thesisId)
                .orElseThrow(() -> new ResourceNotFoundException("Thesis not found: " + thesisId));
        ResultView v = view(thesis);
        if (!v.ready()) throw new BusinessRuleException("All milestones must be approved before generating the result");

        FinalResult result = finalResultRepository.findByThesisId(thesisId)
                .orElseGet(() -> FinalResult.builder().thesis(thesis).build());
        result.setTotalMarks(v.total());
        result.setObtainedMarks(v.obtained());
        result.setPercentage(v.percentage());
        result.setStatus("COMPLETED");
        result.setGrade(gradeStrategy.grade(v.percentage()));   // Strategy pattern
        result.setGeneratedAt(LocalDateTime.now());
        finalResultRepository.save(result);

        thesis.setStatus(ThesisStatus.COMPLETED);
        thesisRepository.save(thesis);
        return result;
    }

    private Integer latestMarks(Milestone m) {
        return evaluationRepository.findBySubmissionMilestoneId(m.getId()).stream()
                .filter(e -> e.getMarks() != null)
                .max(Comparator.comparingInt(e -> e.getSubmission().getVersion()))
                .map(Evaluation::getMarks).orElse(null);
    }
}