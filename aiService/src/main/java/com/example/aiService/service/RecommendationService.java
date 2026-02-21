package com.example.aiService.service;

import com.example.aiService.entity.Recommendation;

import java.util.List;
import java.util.Optional;

public interface RecommendationService {
    List<Recommendation> getUserRecommendation(String userId);

   Recommendation getActivityRecommendation(String activityId);
}
