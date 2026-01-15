package com.smarthabit.main.analyzer;

import com.smarthabit.main.model.EmotionRecord;

import java.util.List;

public interface EmotionAnalyzer {
    String analyzerPattern(List<EmotionRecord> records);
    double calculateStabilityScore(List<EmotionRecord> records);
    String generateInsights(List<EmotionRecord> records);
}
