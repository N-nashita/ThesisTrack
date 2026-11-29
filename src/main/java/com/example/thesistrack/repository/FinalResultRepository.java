package com.example.thesistrack.repository;

import com.example.thesistrack.model.FinalResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FinalResultRepository extends JpaRepository<FinalResult, Long> {
    Optional<FinalResult> findByThesisId(Long thesisId);
}