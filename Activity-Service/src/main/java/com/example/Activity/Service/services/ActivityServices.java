package com.example.Activity.Service.services;

import com.example.Activity.Service.Reposistry.ActivityRepo;
import com.example.Activity.Service.dto.ActivityRequest;
import com.example.Activity.Service.dto.ActivityResponse;
import com.example.Activity.Service.entity.Activity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityServices implements ActivityService{

 private final ActivityRepo repo;
 private final userValidationService validate;
 private final KafkaTemplate<String, Activity> kafkaTemplate;

 @Value("${kafka.topic.name}")
 private String topicName;



    @Override
    public ActivityResponse trackActivity(ActivityRequest request) {
      boolean validuser =  validate.validateUser(String.valueOf(request.getUserId()));

    if(!validuser){
        throw new RuntimeException("Invalid user "+request.getUserId());
    }

          Activity activity = Activity.builder()
                  .userId(request.getUserId())
                  .caloriesBurned(request.getCaloriesBurned())
                  .duration(request.getDuration())
                  .additionalMetric(request.getAdditionalMetric())
                  .startTime(request.getStartTime())
                  .type(request.getType())

                  .build();

          Activity savedActivity = repo.save(activity);

          try{
              kafkaTemplate.send(topicName, String.valueOf(savedActivity.getUserId()), savedActivity);

          }
          catch (Exception e){
              e.printStackTrace();
          }
          return mapToResponse(savedActivity);

    }

    private ActivityResponse mapToResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
         response.setUserId(activity.getUserId());
         response.setDuration(activity.getDuration());
         response.setStartTime(activity.getStartTime());
         response.setCaloriesBurned(activity.getCaloriesBurned());
         response.setAdditionalMetric(activity.getAdditionalMetric());
         response.setCreatedAt(activity.getCreatedAt());
         response.setType(activity.getType());
         response.setUpdatedAt(activity.getUpdatedAt());
         return response;


    }
}
