package com.example.thesistrack.config;

import com.example.thesistrack.grading.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GradingConfig {

    @Bean
    public GradeStrategy gradeStrategy(@Value("${app.grading:letter}") String mode) {
        return "passfail".equalsIgnoreCase(mode) ? new PassFailGradeStrategy() : new LetterGradeStrategy();
    }
}