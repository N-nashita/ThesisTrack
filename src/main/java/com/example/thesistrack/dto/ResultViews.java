package com.example.thesistrack.dto;

import com.example.thesistrack.model.*;
import java.util.List;

public final class ResultViews {
    private ResultViews() {}

    public record MarkRow(String title, Integer marks, int total, MilestoneStatus status) {}
    public record ResultView(Thesis thesis, List<MarkRow> rows, int obtained, int total,
                             double percentage, boolean ready, FinalResult result) {}
}