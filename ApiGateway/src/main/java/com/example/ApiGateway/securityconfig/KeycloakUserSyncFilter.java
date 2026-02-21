package com.example.ApiGateway.securityconfig;

import com.example.ApiGateway.userValidation.RegisterRequest;
import com.example.ApiGateway.userValidation.UserService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.text.ParseException;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeycloakUserSyncFilter implements WebFilter {
    private final UserService userService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-ID");
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");

        // ✅ If no token, just continue (NEVER return null)
        if (token == null || token.isBlank()) {
            return chain.filter(exchange);
        }

        RegisterRequest registerRequest = getUserDetails(token);

        // If X-User-ID missing, take it from token sub
        if (userId == null && registerRequest != null) {
            userId = String.valueOf(registerRequest.getKeycloakId());
        }

        // If still no userId, continue
        if (userId == null || userId.isBlank()) {
            return chain.filter(exchange);
        }

        String finalUserId = userId;

        // ✅ Only auto-register when email exists AND is a real email
        boolean canRegister =
                registerRequest != null
                        && registerRequest.getEmail() != null
                        && !registerRequest.getEmail().isBlank()
                        && registerRequest.getEmail().contains("@");

        return userService.validateUser(finalUserId)
                .flatMap(exist -> {
                    if (!exist) {
                        if (canRegister) {
                            return userService.registerUser(registerRequest)
                                    // ✅ IMPORTANT: do not fail the request if register returns 400
                                    .onErrorResume(e -> {
                                        log.warn("Auto-registration failed for userId={}, email={}, error={}",
                                                finalUserId,
                                                registerRequest.getEmail(),
                                                e.getMessage());
                                        return Mono.empty();
                                    })
                                    .then();
                        } else {
                            log.warn("Skipping auto-registration: invalid/missing email for userId={}, email={}",
                                    finalUserId,
                                    (registerRequest == null ? null : registerRequest.getEmail()));
                            return Mono.empty();
                        }
                    } else {
                        log.info("user already exist");
                        return Mono.empty();
                    }
                })
                .then(Mono.defer(() -> {
                    ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                            .header("X-User-ID", finalUserId)
                            .build();

                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                }));
    }

    private RegisterRequest getUserDetails(String token) {
        try {
            String tokenWithoutBearer = token.replace("Bearer", "").trim();
            SignedJWT signedJWT = SignedJWT.parse(tokenWithoutBearer);
            JWTClaimsSet claim = signedJWT.getJWTClaimsSet();

            RegisterRequest request = new RegisterRequest();

            // ✅ keep only real email; if it's "admin" it will be treated as invalid and registration will be skipped
            String email = claim.getStringClaim("email");
            if (email != null && !email.contains("@")) {
                email = null;
            }

            request.setEmail(email);
            request.setFirstName(claim.getStringClaim("given_name"));
            request.setLastName(claim.getStringClaim("family_name"));
            request.setKeycloakId(claim.getStringClaim("sub"));
            request.setPassword("dummy123");

            return request;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
}