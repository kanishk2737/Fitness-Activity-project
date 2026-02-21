package com.fitness.user.service;

import com.fitness.user.Reposistry.UserRepo;
import com.fitness.user.dto.RegisterRequest;
import com.fitness.user.dto.UserResponse;
import com.fitness.user.user.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
public class UserService implements service {

    private final UserRepo repo;

    @Override
    @Transactional
    public UserResponse request(RegisterRequest registerRequest) {

        // ✅ DEBUG LOG (THIS WILL EXPOSE THE BUG)
        log.info("REGISTER REQUEST -> email={}, keycloakId={}, firstName={}, lastName={}",
                registerRequest.getEmail(),
                registerRequest.getKeycloakId(),
                registerRequest.getFirstName(),
                registerRequest.getLastName()
        );

        // Optional: quick guard to see it clearly
        if (registerRequest.getKeycloakId() == null || registerRequest.getKeycloakId().isBlank()) {
            log.warn("keycloakId is NULL/blank in RegisterRequest for email={}. This is why DB saves null.",
                    registerRequest.getEmail());
        }

        // If email already exists, update keycloakId if missing
        if (repo.existsByEmail(registerRequest.getEmail())) {
            User existingUser = repo.findByEmail(registerRequest.getEmail());

            // ✅ IMPORTANT FIX: update keycloakId if DB has null and request has value
            if ((existingUser.getKeycloakId() == null || existingUser.getKeycloakId().isBlank())
                    && registerRequest.getKeycloakId() != null
                    && !registerRequest.getKeycloakId().isBlank()) {

                existingUser.setKeycloakId(registerRequest.getKeycloakId());
                existingUser.setFirstName(registerRequest.getFirstName());
                existingUser.setLastName(registerRequest.getLastName());

                existingUser = repo.save(existingUser);

                log.info("Updated existing user keycloakId in DB -> email={}, keycloakId={}",
                        existingUser.getEmail(), existingUser.getKeycloakId());
            } else {
                log.info("Existing user found. No keycloakId update performed -> email={}, dbKeycloakId={}, reqKeycloakId={}",
                        existingUser.getEmail(),
                        existingUser.getKeycloakId(),
                        registerRequest.getKeycloakId());
            }

            return toResponse(existingUser);
        }

        // New user insert
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPassword(registerRequest.getPassword());
        user.setKeycloakId(registerRequest.getKeycloakId()); // <-- will save NULL if request has NULL
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());

        User savedUser = repo.save(user);

        log.info("New user saved -> id={}, email={}, keycloakId={}",
                savedUser.getId(), savedUser.getEmail(), savedUser.getKeycloakId());

        return toResponse(savedUser);
    }

    @Override
    public UserResponse getUser(String userId) {
        User user = repo.findById(userId)
                .orElseThrow(() -> new RuntimeException("no user find by this id"));

        // ✅ You were NOT returning keycloakId earlier → add it to confirm DB value
        return toResponse(user);
    }

    @Override
    public Boolean existByUserId(String id) {
        // This checks by keycloakId (sub)
        boolean exists = repo.existsByKeycloakId(id);
        log.info("existsByKeycloakId({}) -> {}", id, exists);
        return exists;
    }

    // ===== Helper mapper =====
    private UserResponse toResponse(User user) {
        UserResponse userResponse = new UserResponse();
        userResponse.setEmail(user.getEmail());
        userResponse.setKeycloakId(user.getKeycloakId()); // ✅ important for debugging
        userResponse.setPassword(user.getPassword());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setCreateAt(user.getCreateAt());
        userResponse.setUpdatedAt(user.getUpdatedAt());
        return userResponse;
    }
}