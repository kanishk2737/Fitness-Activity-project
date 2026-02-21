package com.example.Activity.Service.services;

import com.example.Activity.Service.dto.ActivityRequest;
import com.example.Activity.Service.dto.ActivityResponse;


public interface ActivityService {
    ActivityResponse trackActivity(ActivityRequest request);
}
