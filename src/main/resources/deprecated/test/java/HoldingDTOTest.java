import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.HoldingDTO;
import com.neueda.leap.src.DTOs.InstrumentDTO;
import com.neueda.leap.src.Enums.AssetClassEnum;

class HoldingDTOTest {
/*
    private final InstrumentDTO aapl = new InstrumentDTO("Apple", "AAPL", AssetClassEnum.EQUITY_US, "USD");

    @Test
    @DisplayName("Should create a valid HoldingDTO that exposes its instrument")
    void testValidHoldingCreation() {
        Instant now = Instant.now();
        HoldingDTO holding = new HoldingDTO(aapl, new BigDecimal("10.5"), new BigDecimal("175.25"), now);

        assertSame(aapl, holding.instrument());
        assertEquals("AAPL", holding.instrumentId());
        assertEquals(AssetClassEnum.EQUITY_US, holding.instrument().getAssetClass());
        assertEquals(new BigDecimal("10.5"), holding.quantity());
        assertEquals(new BigDecimal("175.25"), holding.averagePrice());
        assertEquals(now, holding.lastUpdated());
    }

    @Test
    @DisplayName("Should value the holding at the instrument's latest price")
    void testMarketValue() {
        aapl.setPrice(new BigDecimal("200"));
        HoldingDTO holding = new HoldingDTO(aapl, new BigDecimal("2"), new BigDecimal("150"), Instant.now());

        assertEquals(0, new BigDecimal("400").compareTo(holding.marketValue()));
    }

    @Test
    @DisplayName("Should reject a missing instrument")
    void testNullInstrument() {
        assertThrows(IllegalArgumentException.class, () ->
            new HoldingDTO(null, BigDecimal.ONE, BigDecimal.ONE, Instant.now()));
    }

    @Test
    @DisplayName("Should block negative or null quantities and prices")
    void testInvalidValues() {
        Instant now = Instant.now();
        InstrumentDTO fx = new InstrumentDTO("Pound/Dollar", "GBP/USD", AssetClassEnum.FX, "USD");

        assertThrows(IllegalArgumentException.class, () -> new HoldingDTO(fx, new BigDecimal("-1.0"), new BigDecimal("1.25"), now));
        assertThrows(IllegalArgumentException.class, () -> new HoldingDTO(fx, new BigDecimal("100"), new BigDecimal("-0.01"), now));
        assertThrows(IllegalArgumentException.class, () -> new HoldingDTO(fx, null, BigDecimal.ONE, now));
        assertThrows(IllegalArgumentException.class, () -> new HoldingDTO(fx, BigDecimal.ONE, null, now));
    }

    @Test
    @DisplayName("Should reject null timestamp")
    void testNullTimestamp() {
        assertThrows(IllegalArgumentException.class, () ->
            new HoldingDTO(aapl, BigDecimal.TEN, BigDecimal.ONE, null));
    }
 */
}
