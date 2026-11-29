package com.example.thesistrack.grading;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeStrategyTest {

    @Test
    void letterGrade_usesPercentageRanges() {
        GradeStrategy s = new LetterGradeStrategy();
        assertEquals("A+", s.grade(83));
        assertEquals("C", s.grade(52.5));
        assertEquals("F", s.grade(30));
    }

    @Test
    void passFail_splitsAtForty() {
        GradeStrategy s = new PassFailGradeStrategy();
        assertEquals("PASS", s.grade(40));
        assertEquals("FAIL", s.grade(39.9));
    }
}