package com.example.thesistrack.grading;

public class LetterGradeStrategy implements GradeStrategy {
    @Override
    public String grade(double p) {
        if (p >= 80) return "A+";
        if (p >= 70) return "A";
        if (p >= 60) return "B";
        if (p >= 50) return "C";
        if (p >= 40) return "D";
        return "F";
    }
}