package com.fitness.user.contoller;

import com.fitness.user.dto.RegisterRequest;
import com.fitness.user.dto.UserResponse;
import com.fitness.user.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {
    private UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable String id){
        return ResponseEntity.ok( userService.getUser(id));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid  @RequestBody RegisterRequest request){

        return ResponseEntity.ok(userService.request(request));
    }

    @GetMapping("/{id}/validate")
    public ResponseEntity<Boolean> validatebyId(@PathVariable String id){
        return ResponseEntity.ok( userService.existByUserId(id));
    }

}
