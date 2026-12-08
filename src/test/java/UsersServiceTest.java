import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.EmailConflictException;
import com.neueda.leap.src.Exception.RegistrationException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Service.UsersService;
import com.neueda.leap.src.repo.TradingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class UsersServiceTest {
    private TradingRepository repository;
    private UsersService usersService;

    @BeforeEach
    void setUp() {
        repository = mock(TradingRepository.class);
        usersService = new UsersService(repository, new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder());
    }

    @Test
    void customerRegistrationAssignsPromotionalCash() {
        CustomerRequest request = request("ada@example.com", "password", RoleEnum.CUSTOMER);
        Customer created = new Customer(1, "Ada", "Lovelace", request.getEmail(), request.getPassword(),
                request.getRole(), 10000.00, Timestamp.from(Instant.now()), AccountStatusEnum.ACTIVE);
        when(repository.createCustomer(request)).thenReturn(created);

        ResponseEntity<Customer> response = usersService.createCustomer(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(10000.00, request.getCash());
        assertEquals(created, response.getBody());
        verify(repository).createCustomer(request);
    }

    @Test
    void staffRegistrationDoesNotReceivePromotionalCash() {
        CustomerRequest request = request("staff@example.com", "password", RoleEnum.SUPPORT);
        when(repository.createCustomer(request)).thenReturn(
                new Customer(2, request.getFirstName(), request.getLastName(), request.getEmail(), request.getPassword(),
                        request.getRole(), null, null, AccountStatusEnum.ACTIVE));

        usersService.createCustomer(request);

        assertNull(request.getCash());
        verify(repository).createCustomer(request);
    }

    @Test
    void duplicateEmailIsRejectedBeforeCreatingCustomer() {
        CustomerRequest request = request("ada@example.com", "password", RoleEnum.CUSTOMER);
        when(repository.getCustomerByEmail(request.getEmail())).thenReturn(customer());

        assertThrows(EmailConflictException.class, () -> usersService.createCustomer(request));

        verify(repository, never()).createCustomer(request);
    }

    @Test
    void malformedEmailOrWhitespaceInCredentialsIsRejected() {
        List<CustomerRequest> invalidRequests = List.of(
                request("adaexample.com", "password", RoleEnum.CUSTOMER),
                request("ada@@example.com", "password", RoleEnum.CUSTOMER),
                request("ada@", "password", RoleEnum.CUSTOMER),
                request("ada @example.com", "password", RoleEnum.CUSTOMER),
                request("ada@example.com", "pass word", RoleEnum.CUSTOMER),
                request("ada@example.com", "short7", RoleEnum.CUSTOMER));

        for (CustomerRequest request : invalidRequests) {
            assertThrows(RegistrationException.class, () -> usersService.createCustomer(request));
        }

        verify(repository, never()).createCustomer(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void invalidNamesAndEmailCharactersAreRejected() {
        List<CustomerRequest> invalidRequests = List.of(
                named("A", "Lovelace"),
                named("A".repeat(21), "Lovelace"),
                named("Ada1", "Lovelace"),
                named("Ada", "Love lace"),
                named("Adá", "Lovelace"),
                request("ada@example", "password", RoleEnum.CUSTOMER),
                request("1ada@example.com", "password", RoleEnum.CUSTOMER),
                request(".ada@example.com", "password", RoleEnum.CUSTOMER),
                request("ada.@example.com", "password", RoleEnum.CUSTOMER),
                request("ada@.example.com", "password", RoleEnum.CUSTOMER),
                request("ada@example.com.", "password", RoleEnum.CUSTOMER),
                request("a..da@example.com", "password", RoleEnum.CUSTOMER),
                request("ada!@example.com", "password", RoleEnum.CUSTOMER),
                request("ada\t@example.com", "password", RoleEnum.CUSTOMER));

        for (CustomerRequest request : invalidRequests) {
            assertThrows(RegistrationException.class, () -> usersService.createCustomer(request));
        }

        verify(repository, never()).createCustomer(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void validNamesAndEmailsAreAccepted() {
        CustomerRequest request = new CustomerRequest("Mary-Jane", "O'Neil", "mary_jane+test2@mail.example.com",
                "password", RoleEnum.CUSTOMER, null);
        when(repository.createCustomer(request)).thenReturn(customer());

        assertEquals(HttpStatus.CREATED, usersService.createCustomer(request).getStatusCode());
    }

    @Test
    void customerLookupsReturnFoundCustomersAndRejectMissingOnes() {
        Customer customer = customer();
        when(repository.getCustomerById(1)).thenReturn(customer);
        when(repository.getCustomerByEmail(customer.getEmail())).thenReturn(customer);

        assertEquals(customer, usersService.getCustomerById(1).getBody());
        assertEquals(customer, usersService.getCustomerByEmail(customer.getEmail()).getBody());
        assertThrows(ResourceNotFoundException.class, () -> usersService.getCustomerById(999));
        assertThrows(ResourceNotFoundException.class, () -> usersService.getCustomerByEmail("missing@example.com"));
    }

    private CustomerRequest request(String email, String password, RoleEnum role) {
        return new CustomerRequest("Ada", "Lovelace", email, password, role, null);
    }

    private CustomerRequest named(String firstName, String lastName) {
        return new CustomerRequest(firstName, lastName, "ada@example.com", "password", RoleEnum.CUSTOMER, null);
    }

    private Customer customer() {
        return new Customer(1, "Ada", "Lovelace", "ada@example.com", "password",
                RoleEnum.CUSTOMER, 10000.00, null, AccountStatusEnum.ACTIVE);
    }
}