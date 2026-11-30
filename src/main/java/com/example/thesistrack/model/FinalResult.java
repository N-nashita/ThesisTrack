package com.example.thesistrack.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "final_results")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FinalResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "thesis_id", nullable = false, unique = true)
    private Thesis thesis;

    private int totalMarks;
    private int obtainedMarks;
    private double percentage;
    private String status;
    private String grade;
    private LocalDateTime generatedAt;
}