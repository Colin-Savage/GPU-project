import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.InstrumentDTO;
import com.neueda.leap.src.Enums.AssetClassEnum;

public class InstrumentDTOTest {
    /*
    private InstrumentDTO nvidia;
    private InstrumentDTO costco;

    @BeforeEach
    public void setUp() {
        nvidia = new InstrumentDTO("Nvidia", "Nvda", AssetClassEnum.EQUITY_US, "usd");
        costco = new InstrumentDTO("Costco", "CoST", AssetClassEnum.EQUITY_US, "USD");
    }

    @Test
    @DisplayName("Tests constructor and getters, including upper-casing of ticker and currency")
    public void testConstrAndGetters() {
        assertNotEquals(nvidia, costco);
        assertEquals("NVDA", nvidia.getTicker());
        assertEquals("Nvidia", nvidia.getName());
        assertEquals("USD", nvidia.getCurrency());
        assertEquals(AssetClassEnum.EQUITY_US, nvidia.getAssetClass());
        assertEquals(0, BigDecimal.ZERO.compareTo(nvidia.getPrice()));
        assertTrue(nvidia.isTradable());
    }

    @Test
    public void testSetters() {
        nvidia.setPrice(new BigDecimal("202.06"));
        assertEquals(new BigDecimal("202.06"), nvidia.getPrice());
        costco.setTicker("cost");
        assertEquals("COST", costco.getTicker());
        costco.setName("Starbucks");
        assertEquals("Starbucks", costco.getName());
        nvidia.setTradable(false);
        assertFalse(nvidia.isTradable());
    }

    @Test
    public void testRejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> nvidia.setPrice(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> nvidia.setPrice(null));
    }

    @Test
    public void testEqualityByTicker() {
        assertEquals(nvidia, new InstrumentDTO("Other name", "NVDA", AssetClassEnum.EQUITY_US, "USD"));
    }
     */
}
