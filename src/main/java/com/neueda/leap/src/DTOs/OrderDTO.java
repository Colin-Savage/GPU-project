package com.neueda.leap.src.DTOs;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;

/**
 * A client's instruction to buy or sell an instrument (BR-04).
 * orderId doubles as the CashLedgerDTO transactionId (BR-15).
 */
public class OrderDTO {
    private final UUID orderId;
    private final UUID customerId;          // BR-02, BR-14
    private final InstrumentDTO instrument;
    private final OrderSideEnum side;
    private final BigDecimal quantity;
    private BigDecimal price;               // indicative at submission, execution price once filled (BR-08, BR-13)
    private OrderStatusEnum status;
    private final Instant createdAt;

    public OrderDTO(UUID orderId, UUID customerId, InstrumentDTO instrument, OrderSideEnum side,
                    BigDecimal quantity, BigDecimal price, Instant createdAt) {
        this.orderId = orderId != null ? orderId : UUID.randomUUID();
        this.customerId = Objects.requireNonNull(customerId, "Customer ID cannot be null");
        this.instrument = Objects.requireNonNull(instrument, "Instrument cannot be null");
        this.side = Objects.requireNonNull(side, "Side cannot be null");
        this.quantity = Objects.requireNonNull(quantity, "Quantity cannot be null");
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.price = price != null ? price : instrument.getPrice();
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.status = OrderStatusEnum.SUBMITTED;
    }

    /** Total cash value of the order at its current price. */
    public BigDecimal getNotional() {
        return quantity.multiply(price);
    }

    /** Moves the order along SUBMITTED -> ACCEPTED -> FILLED, or to REJECTED (BR-07). */
    public void updateStatus(OrderStatusEnum next) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException("Cannot move order from " + status + " to " + next);
        }
        status = next;
    }

    /** Records the execution price when the order is filled (BR-08). */
    public void fill(BigDecimal executionPrice) {
        Objects.requireNonNull(executionPrice, "Execution price cannot be null");
        updateStatus(OrderStatusEnum.FILLED);
        this.price = executionPrice;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        return orderId.equals(((OrderDTO) object).orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    public UUID getOrderId() { return orderId; }
    public UUID getCustomerId() { return customerId; }
    public InstrumentDTO getInstrument() { return instrument; }
    public OrderSideEnum getSide() { return side; }
    public BigDecimal getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public OrderStatusEnum getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
