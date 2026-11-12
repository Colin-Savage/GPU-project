import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.CashLedgerDTO;
import com.neueda.leap.src.DTOs.HoldingDTO;
import com.neueda.leap.src.DTOs.InstrumentDTO;
import com.neueda.leap.src.DTOs.OrderDTO;
import com.neueda.leap.src.DTOs.PortfolioDTO;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;

class PortfolioDTOTest {
/*
    private final UUID clientId = UUID.randomUUID();
    private final Instant now = Instant.now();
    private InstrumentDTO btc;
    private PortfolioDTO portfolio;

    private CashLedgerDTO entry(UUID client, CashLedgerDTO.LedgerType type, CashLedgerDTO.BalanceType bal, String ccy, String amount) {
        return CashLedgerDTO.of(client, UUID.randomUUID(), type, bal, ccy, new BigDecimal(amount));
    }

    @BeforeEach
    void setUp() {
        btc = new InstrumentDTO("Bitcoin", "BTC", AssetClassEnum.CRYPTO, "USD");
        btc.setPrice(new BigDecimal("60000"));

        List<CashLedgerDTO> ledger = List.of(
            entry(clientId, CashLedgerDTO.LedgerType.DEPOSIT, CashLedgerDTO.BalanceType.AVAILABLE, "USD", "10000.0000"),
            entry(clientId, CashLedgerDTO.LedgerType.ORDER_PLACED, CashLedgerDTO.BalanceType.AVAILABLE, "USD", "-2500.0000"),
            entry(clientId, CashLedgerDTO.LedgerType.ORDER_PLACED, CashLedgerDTO.BalanceType.HELD, "USD", "2500.0000"),
            entry(clientId, CashLedgerDTO.LedgerType.DEPOSIT, CashLedgerDTO.BalanceType.AVAILABLE, "GBP", "300.0000"));

        HoldingDTO btcHolding = new HoldingDTO(btc, new BigDecimal("0.5"), new BigDecimal("55000"), now);
        portfolio = new PortfolioDTO(clientId, ledger, Map.of("BTC", btcHolding), now);
    }

    @Test
    @DisplayName("Should expose client, holdings and timestamp")
    void testValidPortfolioCreation() {
        assertEquals(clientId, portfolio.clientId());
        assertEquals(now, portfolio.asOfTimestamp());
        assertNotNull(portfolio.getHolding("BTC"));
        assertEquals(new BigDecimal("0.5"), portfolio.getHolding("BTC").quantity());
    }

    @Test
    @DisplayName("Should derive available and held cash per currency from the ledger")
    void testBalancesDerivedFromLedger() {
        assertEquals(0, new BigDecimal("7500").compareTo(portfolio.getAvailableBalance("USD")));
        assertEquals(0, new BigDecimal("2500").compareTo(portfolio.getHeldBalance("usd")));
        assertEquals(0, new BigDecimal("300").compareTo(portfolio.getAvailableBalance("GBP")));
        assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getAvailableBalance("INR")));
    }

    @Test
    @DisplayName("Should handle empty ledger and holdings gracefully")
    void testEmptyPortfolio() {
        PortfolioDTO empty = new PortfolioDTO(clientId, null, null, Instant.now());

        assertTrue(empty.cashLedger().isEmpty());
        assertTrue(empty.holdings().isEmpty());
        assertNull(empty.getHolding("ANY_INSTRUMENT"));
        assertEquals(0, BigDecimal.ZERO.compareTo(empty.getAvailableBalance("USD")));
    }

    @Test
    @DisplayName("Should enforce immutability of holdings and ledger")
    void testImmutability() {
        HoldingDTO h = portfolio.getHolding("BTC");
        assertThrows(UnsupportedOperationException.class, () -> portfolio.holdings().put("ETH", h));
        assertThrows(UnsupportedOperationException.class, () -> portfolio.cashLedger().add(portfolio.cashLedger().get(0)));

        Map<String, HoldingDTO> mutable = new HashMap<>(Map.of("BTC", h));
        PortfolioDTO copy = new PortfolioDTO(clientId, null, mutable, now);
        mutable.clear();
        assertNotNull(copy.getHolding("BTC"));
    }

    @Test
    @DisplayName("Should reject ledger entries belonging to another client (BR-02)")
    void testRejectsForeignLedgerEntries() {
        CashLedgerDTO foreign = entry(UUID.randomUUID(), CashLedgerDTO.LedgerType.DEPOSIT, CashLedgerDTO.BalanceType.AVAILABLE, "USD", "1.0000");

        assertThrows(IllegalArgumentException.class, () -> new PortfolioDTO(clientId, List.of(foreign), null, now));
    }

    @Test
    @DisplayName("Should throw exception for missing identity or timestamp")
    void testPortfolioValidationConstraints() {
        assertThrows(IllegalArgumentException.class, () -> new PortfolioDTO(null, null, null, now));
        assertThrows(IllegalArgumentException.class, () -> new PortfolioDTO(clientId, null, null, null));
    }

    @Test
    @DisplayName("BR-05: buy orders need enough available cash in the instrument's currency")
    void testCanPlaceBuy() {
        OrderDTO affordable = new OrderDTO(null, clientId, btc, OrderSideEnum.BUY, new BigDecimal("0.1"), null, null);   // 6,000
        OrderDTO tooBig = new OrderDTO(null, clientId, btc, OrderSideEnum.BUY, new BigDecimal("1"), null, null);         // 60,000

        assertTrue(portfolio.canPlace(affordable));
        assertFalse(portfolio.canPlace(tooBig));
    }

    @Test
    @DisplayName("BR-05: sell orders need a sufficient holding")
    void testCanPlaceSell() {
        OrderDTO ok = new OrderDTO(null, clientId, btc, OrderSideEnum.SELL, new BigDecimal("0.5"), null, null);
        OrderDTO tooMany = new OrderDTO(null, clientId, btc, OrderSideEnum.SELL, new BigDecimal("0.6"), null, null);
        InstrumentDTO eth = new InstrumentDTO("Ether", "ETH", AssetClassEnum.CRYPTO, "USD");
        OrderDTO notOwned = new OrderDTO(null, clientId, eth, OrderSideEnum.SELL, BigDecimal.ONE, null, null);

        assertTrue(portfolio.canPlace(ok));
        assertFalse(portfolio.canPlace(tooMany));
        assertFalse(portfolio.canPlace(notOwned));
    }

    @Test
    @DisplayName("BR-02/BR-05: reject orders for untradable instruments or other clients")
    void testCannotPlaceInvalidOrders() {
        OrderDTO otherClient = new OrderDTO(null, UUID.randomUUID(), btc, OrderSideEnum.BUY, new BigDecimal("0.01"), null, null);
        assertFalse(portfolio.canPlace(otherClient));

        btc.setTradable(false);
        OrderDTO untradable = new OrderDTO(null, clientId, btc, OrderSideEnum.BUY, new BigDecimal("0.01"), null, null);
        assertFalse(portfolio.canPlace(untradable));
    }

 */
}
