import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.CustomerDTO;
import com.neueda.leap.src.Enums.AccountStatusEnum;

public class CustomerDTOTest {
/*
    @Test
    void testConstructorAndGetters() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.now();

        CustomerDTO customer = new CustomerDTO(id, "test@example.com", "securePassword123", createdAt, AccountStatusEnum.ACTIVE);

        assertEquals(id, customer.getCustomerId());
        assertEquals("test@example.com", customer.getEmail());
        assertEquals("securePassword123", customer.getPassword());
        assertEquals(createdAt, customer.getCreatedAt());
        assertEquals(AccountStatusEnum.ACTIVE, customer.getAccountStatus());
    }

    @Test
    void testSetters() {
        CustomerDTO customer = new CustomerDTO(UUID.randomUUID(), "old@example.com", "oldPass", null, AccountStatusEnum.PENDING);
        UUID newId = UUID.randomUUID();

        customer.setCustomerId(newId);
        customer.setEmail("new@example.com");
        customer.setPassword("newPass");
        customer.setAccountStatus(AccountStatusEnum.ACTIVE);

        assertEquals(newId, customer.getCustomerId());
        assertEquals("new@example.com", customer.getEmail());
        assertEquals("newPass", customer.getPassword());
        assertEquals(AccountStatusEnum.ACTIVE, customer.getAccountStatus());
    }

    @Test
    void testEqualsAndHashCodeBasedOnCustomerId() {
        UUID id = UUID.randomUUID();
        CustomerDTO customer1 = new CustomerDTO(id, "user1@test.com", "pass1", null, AccountStatusEnum.ACTIVE);
        CustomerDTO customer2 = new CustomerDTO(id, "user2@test.com", "pass2", null, AccountStatusEnum.PENDING);
        CustomerDTO customer3 = new CustomerDTO(UUID.randomUUID(), "user1@test.com", "pass1", null, AccountStatusEnum.ACTIVE);

        assertEquals(customer1, customer2, "Customers with matching IDs must be equal");
        assertEquals(customer1.hashCode(), customer2.hashCode());
        assertNotEquals(customer1, customer3, "Customers with different IDs must not be equal");
    }
 */
}
