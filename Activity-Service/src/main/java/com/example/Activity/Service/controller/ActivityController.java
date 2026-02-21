package com.example.Activity.Service.controller;

import com.example.Activity.Service.dto.ActivityRequest;
import com.example.Activity.Service.dto.ActivityResponse;
import com.example.Activity.Service.services.ActivityServices;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/activities")
@AllArgsConstructor
public class ActivityController {

    private ActivityServices activityServices;

    @PostMapping()
    public ResponseEntity<ActivityResponse> trackActivity(@RequestBody ActivityRequest request){


        return ResponseEntity.ok(activityServices.trackActivity(request));
    }
}
