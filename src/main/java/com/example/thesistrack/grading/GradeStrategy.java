package com.example.thesistrack.grading;

/** Strategy: deduct grade from percentage. */
public interface GradeStrategy {
    String grade(double percentage);
}