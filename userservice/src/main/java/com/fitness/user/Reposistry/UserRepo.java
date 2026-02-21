package com.fitness.user.Reposistry;

import com.fitness.user.user.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User,String> {
    Boolean existsByEmail(String email);

    boolean existsByKeycloakId(String keycloakId);


    User findByEmail(@NotBlank(message = "email is required") @Email(message = "Invalid email format") String email);
}
