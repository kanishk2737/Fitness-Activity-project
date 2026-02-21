package com.example.aiService.service;

import com.example.aiService.entity.Recommendation;
import com.example.aiService.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImplement implements RecommendationService {

    private  final RecommendationRepository repo;

    @Override
    public List<Recommendation> getUserRecommendation(String userId) {
        return repo.findByUserId(userId);
    }

    @Override
    public Recommendation getActivityRecommendation(String activityId) {
        return repo.findByActivityId(activityId).orElseThrow(()-> new RuntimeException("No recommendation for this activity " +activityId ));
    }

}
