package com.example.Activity.Service.Reposistry;

import com.example.Activity.Service.entity.Activity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityRepo extends MongoRepository<Activity,String> {
}
