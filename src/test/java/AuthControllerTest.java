import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.neueda.leap.src.Controllers.AuthController;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.LoginRequest;
import com.neueda.leap.src.DTOs.LoginResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Service.TradingService;
import com.neueda.leap.src.Service.UsersService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

class AuthControllerTest {
    private UsersService tradingService;
    private JwtEncoder jwtEncoder;
    private AuthController authController;

    @BeforeEach
    void setUp() {
        tradingService = mock(UsersService.class);
        jwtEncoder = mock(JwtEncoder.class);
        authController = new AuthController(tradingService, jwtEncoder, new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder());
    }

    @Test
    void validActiveCustomerReceivesJwt() {
        Instant now = Instant.now();
        Customer customer = new Customer(1, "Ada", "Lovelace", "ada@example.com", new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("test-password"),
                RoleEnum.CUSTOMER, 10000.00, Timestamp.from(now), AccountStatusEnum.ACTIVE);
        Jwt jwt = Jwt.withTokenValue("signed.jwt.token")
                .header("alg", "HS256")
                .subject(customer.getEmail())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .claim("roles", List.of("CUSTOMER"))
                .build();
        when(tradingService.getCustomerByEmail(customer.getEmail())).thenReturn(ResponseEntity.ok(customer));
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

        ResponseEntity<LoginResponse> response = authController.login(
                new LoginRequest(customer.getEmail(), "test-password"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("signed.jwt.token", response.getBody().token());

        ArgumentCaptor<JwtEncoderParameters> claimsCaptor = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(claimsCaptor.capture());
        assertEquals("Ada", claimsCaptor.getValue().getClaims().getClaim("firstName"));
        assertEquals("Lovelace", claimsCaptor.getValue().getClaims().getClaim("lastName"));
    }

    @Test
    void invalidPasswordDoesNotReceiveJwt() {
        Instant now = Instant.now();
        Customer customer = new Customer(1, "Ada", "Lovelace", "ada@example.com", new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("test-password"),
                RoleEnum.CUSTOMER, 10000.00, Timestamp.from(now), AccountStatusEnum.ACTIVE);
        when(tradingService.getCustomerByEmail(customer.getEmail())).thenReturn(ResponseEntity.ok(customer));

        ResponseEntity<LoginResponse> response = authController.login(
                new LoginRequest(customer.getEmail(), "wrong-password"));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(jwtEncoder, never()).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void missingCredentialsAreRejectedWithoutLookingUpCustomer() {
        ResponseEntity<LoginResponse> missingEmail = authController.login(new LoginRequest(null, "password"));
        ResponseEntity<LoginResponse> missingPassword = authController.login(new LoginRequest("ada@example.com", null));

        assertEquals(HttpStatus.UNAUTHORIZED, missingEmail.getStatusCode());
        assertNull(missingEmail.getBody());
        assertEquals(HttpStatus.UNAUTHORIZED, missingPassword.getStatusCode());
        assertNull(missingPassword.getBody());
        verify(tradingService, never()).getCustomerByEmail(any());
        verify(jwtEncoder, never()).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void missingOrInactiveCustomerDoesNotReceiveJwt() {
        when(tradingService.getCustomerByEmail("missing@example.com")).thenReturn(ResponseEntity.ok(null));
        Customer suspendedCustomer = new Customer(2, "Ada", "Lovelace", "suspended@example.com",
                "test-password", RoleEnum.CUSTOMER, 10000.00, Timestamp.from(Instant.now()),
                AccountStatusEnum.SUSPENDED);
        when(tradingService.getCustomerByEmail(suspendedCustomer.getEmail()))
                .thenReturn(ResponseEntity.ok(suspendedCustomer));

        ResponseEntity<LoginResponse> missing = authController.login(
                new LoginRequest("missing@example.com", "test-password"));
        ResponseEntity<LoginResponse> suspended = authController.login(
                new LoginRequest(suspendedCustomer.getEmail(), "test-password"));

        assertEquals(HttpStatus.UNAUTHORIZED, missing.getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, suspended.getStatusCode());
        verify(jwtEncoder, never()).encode(any(JwtEncoderParameters.class));
    }
}
