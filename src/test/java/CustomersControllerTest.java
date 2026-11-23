import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.neueda.leap.src.Controllers.CustomersController;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.EmailConflictException;
import com.neueda.leap.src.Exception.RegistrationException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Service.UsersService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class CustomersControllerTest {
    private UsersService usersService;
    private CustomersController customersController;

    @BeforeEach
    void setUp() {
        usersService = mock(UsersService.class);
        customersController = new CustomersController(usersService);
    }

    @Test
    void createCustomerReturnsServiceResponse() {
        CustomerRequest request = new CustomerRequest(
                "Ada", "Lovelace", "ada@example.com", "test-password", RoleEnum.CUSTOMER, null);
        CustomerResponse customerResponse = new CustomerResponse(
                1L, "ada@example.com", "test-password", RoleEnum.CUSTOMER, 10000.00,
                Timestamp.from(Instant.now()), AccountStatusEnum.ACTIVE);
        ResponseEntity<CustomerResponse> serviceResponse =
                ResponseEntity.status(HttpStatus.CREATED).body(customerResponse);
        when(usersService.createCustomer(request)).thenReturn(serviceResponse);

        ResponseEntity<CustomerResponse> response = customersController.createCustomer(request);

        assertSame(serviceResponse, response);
        verify(usersService).createCustomer(request);
    }

    @Test
    void createCustomerPropagatesEmailConflict() {
        CustomerRequest request = new CustomerRequest(
                "Ada", "Lovelace", "ada@example.com", "test-password", RoleEnum.CUSTOMER, null);
        when(usersService.createCustomer(request))
                .thenThrow(new EmailConflictException("Registration failed"));

        EmailConflictException exception = assertThrows(
                EmailConflictException.class, () -> customersController.createCustomer(request));

        assertEquals("Registration failed", exception.getMessage());
        verify(usersService).createCustomer(request);
    }

    @Test
    void createCustomerPropagatesInvalidRegistration() {
        CustomerRequest request = new CustomerRequest(
                "Ada", "Lovelace", "invalid-email", "test-password", RoleEnum.CUSTOMER, null);
        when(usersService.createCustomer(request)).thenThrow(new RegistrationException("Invalid input"));

        RegistrationException exception = assertThrows(
                RegistrationException.class, () -> customersController.createCustomer(request));

        assertEquals("Invalid input", exception.getMessage());
        verify(usersService).createCustomer(request);
    }

    @Test
    void getAllCustomersReturnsCustomersWithOkStatus() {
        List<Customer> customers = List.of(customer(1));
        when(usersService.getAllCustomers()).thenReturn(customers);

        ResponseEntity<List<Customer>> response = customersController.getAllCustomers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(customers, response.getBody());
        verify(usersService).getAllCustomers();
    }

    @Test
    void getCustomerByIdReturnsServiceResponse() {
        Customer customer = customer(1);
        ResponseEntity<Customer> serviceResponse =
                ResponseEntity.status(HttpStatus.OK).body(customer);
        when(usersService.getCustomerById(1)).thenReturn(serviceResponse);

        ResponseEntity<Customer> response = customersController.getCustomerById(1);

        assertSame(serviceResponse, response);
        verify(usersService).getCustomerById(1);
    }

    @Test
    void getCustomerByIdPropagatesNotFound() {
        when(usersService.getCustomerById(99))
                .thenThrow(new ResourceNotFoundException("No user with that id"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> customersController.getCustomerById(99));

        assertEquals("No user with that id", exception.getMessage());
        verify(usersService).getCustomerById(99);
    }

    @Test
    void getCustomerByEmailReturnsServiceResponse() {
        String email = "ada@example.com";
        Customer customer = customer(1);
        ResponseEntity<Customer> serviceResponse =
                ResponseEntity.status(HttpStatus.OK).body(customer);
        when(usersService.getCustomerByEmail(email)).thenReturn(serviceResponse);

        ResponseEntity<Customer> response = customersController.getCustomerByEmail(email);

        assertSame(serviceResponse, response);
        verify(usersService).getCustomerByEmail(email);
    }

    @Test
    void getCustomerByEmailPropagatesNotFound() {
        String email = "missing@example.com";
        when(usersService.getCustomerByEmail(email))
                .thenThrow(new ResourceNotFoundException("No user with that email"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> customersController.getCustomerByEmail(email));

        assertEquals("No user with that email", exception.getMessage());
        verify(usersService).getCustomerByEmail(email);
    }

    private Customer customer(int id) {
        return new Customer(id, "Ada", "Lovelace", "ada@example.com", "test-password",
                RoleEnum.CUSTOMER, 10000.00, Timestamp.from(Instant.now()), AccountStatusEnum.ACTIVE);
    }
}
