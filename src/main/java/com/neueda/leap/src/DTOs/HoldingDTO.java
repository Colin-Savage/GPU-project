package com.neueda.leap.src.DTOs;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A client's position in one instrument (BR-10, BR-12).
 */
public record HoldingDTO(
    InstrumentDTO instrument,  // ticker and asset class come from the instrument
    BigDecimal quantity,       // Supports fractional shares/crypto units
    BigDecimal averagePrice,   // Cost basis for performance tracking
    Instant lastUpdated        // Timestamp of the last filling trade (BR-10, BR-14)
) {
    public HoldingDTO {
        if (instrument == null) {
            throw new IllegalArgumentException("Instrument cannot be null");
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (averagePrice == null || averagePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Average price cannot be negative");
        }
        if (lastUpdated == null) {
            throw new IllegalArgumentException("Last updated timestamp required");
        }
    }

    public String instrumentId() {
        return instrument.getTicker();
    }

    /** Current market value using the instrument's latest quote. */
    public BigDecimal marketValue() {
        return quantity.multiply(instrument.getPrice());
    }
}
