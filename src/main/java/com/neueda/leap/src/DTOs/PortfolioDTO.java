package com.neueda.leap.src.DTOs;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.neueda.leap.src.Enums.OrderSideEnum;

/**
 * A client's snapshot of cash (derived from the ledger) and holdings.
 * Enforces BR-02 (client isolation) and BR-10 (holdings matched with cash balance).
 */
public record PortfolioDTO(
    UUID clientId,                             // BR-02
    List<CashLedgerDTO> cashLedger,            // Append-only entries; balances are derived from these
    Map<String, HoldingDTO> holdings,          // ticker -> holding
    Instant asOfTimestamp                      // BR-14
) {
    public PortfolioDTO {
        if (clientId == null) {
            throw new IllegalArgumentException("Client ID cannot be null");
        }
        if (asOfTimestamp == null) {
            throw new IllegalArgumentException("As-of timestamp required");
        }
        cashLedger = cashLedger != null ? List.copyOf(cashLedger) : Collections.emptyList();
        for (CashLedgerDTO entry : cashLedger) {
            if (!clientId.equals(entry.getClientId())) {
                throw new IllegalArgumentException("Ledger entry belongs to a different client");
            }
        }
        holdings = holdings != null ? Map.copyOf(holdings) : Collections.emptyMap();
    }

    public HoldingDTO getHolding(String instrumentId) {
        return holdings.get(instrumentId);
    }

    public BigDecimal getAvailableBalance(String currency) {
        return sumLedger(currency, CashLedgerDTO.BalanceType.AVAILABLE);
    }

    public BigDecimal getHeldBalance(String currency) {
        return sumLedger(currency, CashLedgerDTO.BalanceType.HELD);
    }

    /** BR-05: instrument is tradable and the client has enough cash (buy) or holding (sell). */
    public boolean canPlace(OrderDTO order) {
        if (!clientId.equals(order.getCustomerId()) || !order.getInstrument().isTradable()) {
            return false;
        }
        if (order.getSide() == OrderSideEnum.BUY) {
            String currency = order.getInstrument().getCurrency();
            return getAvailableBalance(currency).compareTo(order.getNotional()) >= 0;
        }
        HoldingDTO holding = getHolding(order.getInstrument().getTicker());
        return holding != null && holding.quantity().compareTo(order.getQuantity()) >= 0;
    }

    private BigDecimal sumLedger(String currency, CashLedgerDTO.BalanceType type) {
        String code = currency.toUpperCase();
        return cashLedger.stream()
                .filter(e -> e.getBalanceType() == type && e.getCurrency().equals(code))
                .map(CashLedgerDTO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
