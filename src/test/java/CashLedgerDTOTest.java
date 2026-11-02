import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.neueda.leap.src.DTOs.CashLedgerDTO;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;




class CashLedgerDTOTest {

    private final UUID clientId = UUID.randomUUID();
    private final UUID transactionId = UUID.randomUUID();

    @Test
    @DisplayName("Should successfully construct an instance using valid inputs and enforce upper case currency")
    void shouldConstructValidDTO() {
        UUID entryId = UUID.randomUUID();
        Instant now = Instant.now();
        BigDecimal validAmount = new BigDecimal("1500.5000"); // 4 decimal places

        CashLedgerDTO dto = new CashLedgerDTO(
                entryId, clientId, transactionId, 
                CashLedgerDTO.LedgerType.DEPOSIT, 
                CashLedgerDTO.BalanceType.AVAILABLE, 
                "usd", validAmount, now
        );

        assertThat(dto.getId()).isEqualTo(entryId);
        assertThat(dto.getClientId()).isEqualTo(clientId);
        assertThat(dto.getTransactionId()).isEqualTo(transactionId);
        assertThat(dto.getType()).isEqualTo(CashLedgerDTO.LedgerType.DEPOSIT);
        assertThat(dto.getBalanceType()).isEqualTo(CashLedgerDTO.BalanceType.AVAILABLE);
        assertThat(dto.getCurrency()).isEqualTo("USD"); // Enforces upper casing
        assertThat(dto.getAmount()).isEqualByComparingTo("1500.50");
        assertThat(dto.getCreatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Should fall back to generating new IDs and timestamps if null defaults are provided")
    void shouldFallbackOnNullIdAndTimestamp() {
        BigDecimal validAmount = new BigDecimal("50.1234");
        
        CashLedgerDTO dto = new CashLedgerDTO(
                null, clientId, transactionId, 
                CashLedgerDTO.LedgerType.TRADE_EXECUTION, 
                CashLedgerDTO.BalanceType.HELD, 
                "GBP", validAmount, null
        );

        assertThat(dto.getId()).isNotNull();
        assertThat(dto.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should reject and throw exception if any mandatory operational field is null")
    void shouldThrowExceptionOnNullFields() {
        BigDecimal validAmount = new BigDecimal("100.0000");

        assertThatThrownBy(() -> new CashLedgerDTO(null, null, transactionId, CashLedgerDTO.LedgerType.DEPOSIT, CashLedgerDTO.BalanceType.AVAILABLE, "USD", validAmount, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Client ID cannot be null");
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException if financial numeric precision scale is below 4")
    void shouldEnforceScaleSafetyGuard() {
        BigDecimal unsafeAmount = new BigDecimal("100.50"); // Only 2 decimals!

        assertThatThrownBy(() -> CashLedgerDTO.of(clientId, transactionId, CashLedgerDTO.LedgerType.DEPOSIT, CashLedgerDTO.BalanceType.AVAILABLE, "USD", unsafeAmount))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("financial scale safety (min 4 decimals)");
    }

    @Test
    @DisplayName("Should accurately calculate aggregated ledger states across an immutable timeline")
    void shouldAccuratelyCalculateBalanceTimeline() {
        // Simulating the sequential lifecycle events of an order placement
        
        // 1. Initial Deposit entry of $10,000
        CashLedgerDTO entry1 = CashLedgerDTO.of(clientId, UUID.randomUUID(), 
                CashLedgerDTO.LedgerType.DEPOSIT, CashLedgerDTO.BalanceType.AVAILABLE, 
                "USD", new BigDecimal("10000.0000"));

        // 2. Lock $2,500 AVAILABLE cash to purchase shares
        CashLedgerDTO entry2 = CashLedgerDTO.of(clientId, transactionId, 
                CashLedgerDTO.LedgerType.ORDER_PLACED, CashLedgerDTO.BalanceType.AVAILABLE, 
                "USD", new BigDecimal("-2500.0000"));
        
        // 3. Move that locked cash into escrowed HELD cash balance
        CashLedgerDTO entry3 = CashLedgerDTO.of(clientId, transactionId, 
                CashLedgerDTO.LedgerType.ORDER_PLACED, CashLedgerDTO.BalanceType.HELD, 
                "USD", new BigDecimal("2500.0000"));

        List<CashLedgerDTO> ledgerTimeline = List.of(entry1, entry2, entry3);

        // Sum up the final AVAILABLE balance from our append-only stream
        BigDecimal availableBalance = ledgerTimeline.stream()
                .filter(e -> e.getBalanceType() == CashLedgerDTO.BalanceType.AVAILABLE)
                .map(CashLedgerDTO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Sum up the final HELD balance
        BigDecimal heldBalance = ledgerTimeline.stream()
                .filter(e -> e.getBalanceType() == CashLedgerDTO.BalanceType.HELD)
                .map(CashLedgerDTO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(availableBalance).isEqualByComparingTo("7500.0000");
        assertThat(heldBalance).isEqualByComparingTo("2500.0000");
    }
}