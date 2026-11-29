package com.example.thesistrack.grading;

public class PassFailGradeStrategy implements GradeStrategy {
    @Override
    public String grade(double p) { return p >= 40 ? "PASS" : "FAIL"; }
}