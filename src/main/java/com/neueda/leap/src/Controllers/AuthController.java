package com.neueda.leap.src.Controllers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.LoginRequest;
import com.neueda.leap.src.DTOs.LoginResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Service.TradingService;
import com.neueda.leap.src.Service.UsersService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final UsersService usersService;
    private final JwtEncoder jwtEncoder;

    private final PasswordEncoder passwordEncoder;

    public AuthController(UsersService tradingService, JwtEncoder jwtEncoder, PasswordEncoder passwordEncoder) {
        this.usersService = tradingService;
        this.jwtEncoder = jwtEncoder;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request.email() == null || request.password() == null) {
            logger.warn("auth_login outcome=rejected reason=missing_credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Customer customer = usersService.getCustomerByEmail(request.email()).getBody();
        if (customer == null
                || !passwordEncoder.matches(request.password(), customer.getPassword())
                || customer.getAccountStatus() != AccountStatusEnum.ACTIVE) {
            logger.warn("auth_login outcome=rejected reason=invalid_credentials_or_inactive_account");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        logger.info("auth_login outcome=authenticated role={}", customer.getRole());

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("golden-goose")
                .issuedAt(now)
                .expiresAt(now.plus(1, ChronoUnit.HOURS))
                .subject(customer.getEmail())
                .claim("roles", List.of(customer.getRole().name()))
                .claim("firstName", customer.getFirstName())
                .claim("lastName", customer.getLastName())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        logger.info("jwt_provision outcome=issued expiresInSeconds=3600 role={}", customer.getRole());

        return ResponseEntity.ok(new LoginResponse(token));
    }
}
