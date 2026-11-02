import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.ByteArrayInputStream;
import java.security.Timestamp;
import java.security.cert.CertPath;
import java.security.cert.CertificateFactory;
import java.util.Date;

import org.hamcrest.core.Is;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.CustomerDTO;
import com.neueda.leap.src.DTOs.InstrumentDTO;
import com.neueda.leap.src.Enums.AccountStatusEnum;

public class InstrumentDTOTest {
    private InstrumentDTO instrument;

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
    private InstrumentDTO nvidia;
    private InstrumentDTO costco;
    @BeforeEach 
    public void setUp(){
        String tickerN = "Nvda";
        String nameN = "Nvidia";
        String tickerC = "CoST";
        String nameC = "Costco";
        nvidia = new InstrumentDTO(nameN, tickerN);
        costco = new InstrumentDTO(nameC, tickerC);
    }
    @Test 
    @DisplayName("Tests constructors and getter methods for InstrumentDTO")
    public void testConstrAndGetters(){
       
        assertNotNull(nvidia);
        assertNotNull(costco);
        assertNotEquals(nvidia, costco);
        assertEquals(nvidia.getTicker(), "NVDA");
        assertEquals(nvidia.getName(), "Nvidia");
        assertEquals(nvidia.getPrice(), 0.0);
        
    }

    @Test 
    public void testSetters(){
        nvidia.setPrice(202.06);
        assertEquals(nvidia.getPrice(), 202.06);
        costco.setTicker("cost");
        assertEquals(costco.getTicker(), "COST");
        costco.setName("Starbucks");
        assertEquals(costco.getName(), "Starbucks");
    }
}
