package com.neueda.leap.src.DTOs;


import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain Object representing an immutable transaction entry in the Cash Ledger.
 * Simplified version without a Builder class.
 */
public final class CashLedgerDTO {

    private final UUID id;                 // BR-14: Unique entry tracking ID
    private final UUID clientId;           // BR-02: Attributable client identifier
    private final UUID transactionId;      // BR-15: Linkage ID to cross-reference Orders/Fills
    private final LedgerType type;         // BR-15: Nature of the movement
    private final BalanceType balanceType; // BR-05, BR-06: Whether cash is usable or locked
    private final String currency;         // ISO 4217 Currency Code (e.g., "USD")
    private final BigDecimal amount;       // Signed value (+ for inflow, - for outflow)
    private final Instant createdAt;       // BR-14: Audit timestamp

    public enum LedgerType {
        DEPOSIT,
        WITHDRAWAL,
        ORDER_PLACED,
        ORDER_CANCELLED,
        TRADE_EXECUTION
    }

    public enum BalanceType {
        AVAILABLE,
        HELD
    }

    /**
     * All-arguments constructor to directly instantiate the ledger entry.
     */
    public CashLedgerDTO(UUID id, UUID clientId, UUID transactionId, LedgerType type, 
                         BalanceType balanceType, String currency, BigDecimal amount, Instant createdAt) {
        
        this.id = id != null ? id : UUID.randomUUID();
        this.clientId = Objects.requireNonNull(clientId, "Client ID cannot be null");
        this.transactionId = Objects.requireNonNull(transactionId, "Transaction ID cannot be null");
        this.type = Objects.requireNonNull(type, "Ledger type cannot be null");
        this.balanceType = Objects.requireNonNull(balanceType, "Balance type cannot be null");
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null").toUpperCase();
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        
        // Safety Guard: Force correct currency formatting scale (min 4 decimals for crypto/FX)
        if (this.amount.scale() < 4) {
            throw new IllegalArgumentException("Amount must be instantiated with financial scale safety (min 4 decimals).");
        }
    }

    // --- Static Factory Methods for Quick Instantiation ---
    
    public static CashLedgerDTO of(UUID clientId, UUID transactionId, LedgerType type, 
                                   BalanceType balanceType, String currency, BigDecimal amount) {
        return new CashLedgerDTO(UUID.randomUUID(), clientId, transactionId, type, balanceType, currency, amount, Instant.now());
    }

    // --- Getters (No Setters to preserve Immutability) ---
    public UUID getId() { return id; }
    public UUID getClientId() { return clientId; }
    public UUID getTransactionId() { return transactionId; }
    public LedgerType getType() { return type; }
    public BalanceType getBalanceType() { return balanceType; }
    public String getCurrency() { return currency; }
    public BigDecimal getAmount() { return amount; }
    public Instant getCreatedAt() { return createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CashLedgerDTO that = (CashLedgerDTO) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Cash Ledger: [id=%s, client=%s, type=%s, balance=%s, amount=%s %s]", 
                id, clientId, type, balanceType, amount, currency);
    }
}
