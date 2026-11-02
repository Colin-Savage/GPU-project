import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.ByteArrayInputStream;
import java.security.Timestamp;
import java.security.cert.CertPath;
import java.security.cert.CertificateFactory;
import java.util.Date;

import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.CustomerDTO;
import com.neueda.leap.src.Enums.AccountStatusEnum;

public class CustomerDTOTest {
    private CustomerDTO customer;

    // Helper method to create a real java.security.Timestamp safely without Mockito
    private Timestamp createRealTimestamp() {
        try {
            CertificateFactory cf = CertificateFactory.getInstance("X.500");
            // Generates an empty, valid CertPath structure required by the Timestamp constructor
            CertPath certPath = cf.generateCertPath(new ByteArrayInputStream(new byte[0]), "PKCS7");
            return new Timestamp(new Date(), certPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize test Timestamp", e);
        }
    }

      @Test
    void testConstructorAndGetters() {
        // Arrange
        int customerId = 1;
        String email = "test@example.com";
        String password = "securePassword123";
        Timestamp createdAt = null; // Passing null bypasses the JDK restriction entirely
        AccountStatusEnum status = AccountStatusEnum.ACTIVE; 

        // Act
        CustomerDTO customer = new CustomerDTO(customerId, email, password, createdAt, status);

        // Assert
        assertEquals(customerId, customer.getCustomerId());
        assertEquals(email, customer.getEmail());
        assertEquals(password, customer.getPassword());
        assertNull(customer.getCreatedAt()); // Verifies it sets and gets null properly
        assertEquals(status, customer.getAccountStatus());
    }

    @Test
    void testSetters() {
        // Arrange
        CustomerDTO customer = new CustomerDTO(1, "old@example.com", "oldPass", null, AccountStatusEnum.PENDING);

        // Act
        customer.setCustomerId(2);
        customer.setEmail("new@example.com");
        customer.setPassword("newPass");
        customer.setAccountStatus(AccountStatusEnum.ACTIVE);

        // Assert
        assertEquals(2, customer.getCustomerId());
        assertEquals("new@example.com", customer.getEmail());
        assertEquals("newPass", customer.getPassword());
        assertEquals(AccountStatusEnum.ACTIVE, customer.getAccountStatus());
    }

    @Test
    void testEqualsAndHashCodeBasedOnCustomerId() {
        // Arrange
        CustomerDTO customer1 = new CustomerDTO(100, "user1@test.com", "pass1", null, AccountStatusEnum.ACTIVE);
        CustomerDTO customer2 = new CustomerDTO(100, "user2@test.com", "pass2", null, AccountStatusEnum.PENDING);
        CustomerDTO customer3 = new CustomerDTO(200, "user1@test.com", "pass1", null, AccountStatusEnum.ACTIVE);

        // Assert
        assertEquals(customer1, customer2, "Customers with matching IDs must be equal");
        assertEquals(customer1.hashCode(), customer2.hashCode(), "Matching objects must have identical hash codes");
        assertNotEquals(customer1, customer3, "Customers with different IDs must not be equal");
    }
}

