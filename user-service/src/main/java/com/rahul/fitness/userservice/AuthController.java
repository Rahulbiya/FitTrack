package com.rahul.fitness.userservice;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    // practice only: real secrets don't go in code or GitHub
    private static final String SECRET = "fittrack-practice-secret-key-123456";

    private final UserRepository repo;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    private final JwtEncoder jwt = NimbusJwtEncoder
            .withSecretKey(new SecretKeySpec(SECRET.getBytes(), "HmacSHA256"))
            .build();

    public AuthController(UserRepository repo) { this.repo = repo; }

    public record Register(String name, String email, String password) {}
    public record Login(String email, String password) {}

    @PostMapping("/register")
    public User register(@RequestBody Register r) {
        User user = new User(r.name(), r.email());
        user.setPassword(passwords.encode(r.password()));
        return repo.save(user);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Login r) {
        User user = repo.findByEmail(r.email())
                .filter(u -> passwords.matches(r.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        String token = jwt.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return Map.of("token", token, "userId", user.getId());
    }
}