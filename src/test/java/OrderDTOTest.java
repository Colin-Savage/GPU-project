import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.ByteArrayInputStream;
import java.security.Timestamp;
import java.security.cert.CertPath;
import java.security.cert.CertificateFactory;
import java.util.Date;

import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.OrderDTO;
import com.neueda.leap.src.Enums.AccountStatusEnum;

public class OrderDTOTest {
    private OrderDTO order;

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
    
}