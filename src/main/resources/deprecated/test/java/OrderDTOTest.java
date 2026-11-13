import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.neueda.leap.src.DTOs.InstrumentDTO;
import com.neueda.leap.src.DTOs.OrderDTO;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;

public class OrderDTOTest {
    /*
    private final UUID customerId = UUID.randomUUID();
    private InstrumentDTO btc;

    @BeforeEach
    void setUp() {
        btc = new InstrumentDTO("Bitcoin", "BTC", AssetClassEnum.CRYPTO, "USD");
        btc.setPrice(new BigDecimal("60000"));
    }

    @Test
    @DisplayName("New order starts SUBMITTED and defaults to the instrument's indicative price")
    void testConstructionDefaults() {
        OrderDTO order = new OrderDTO(null, customerId, btc, OrderSideEnum.BUY, new BigDecimal("0.5"), null, null);

        assertNotNull(order.getOrderId());
        assertNotNull(order.getCreatedAt());
        assertEquals(customerId, order.getCustomerId());
        assertSame(btc, order.getInstrument());
        assertEquals(OrderStatusEnum.SUBMITTED, order.getStatus());
        assertEquals(new BigDecimal("60000"), order.getPrice());
        assertEquals(0, new BigDecimal("30000").compareTo(order.getNotional()));
    }

    @Test
    @DisplayName("Should follow SUBMITTED -> ACCEPTED -> FILLED and record execution price")
    void testHappyPathLifecycle() {
        OrderDTO order = new OrderDTO(null, customerId, btc, OrderSideEnum.BUY, BigDecimal.ONE, null, null);

        order.updateStatus(OrderStatusEnum.ACCEPTED);
        order.fill(new BigDecimal("60100"));

        assertEquals(OrderStatusEnum.FILLED, order.getStatus());
        assertEquals(new BigDecimal("60100"), order.getPrice());
    }

    @Test
    @DisplayName("Should block illegal status transitions")
    void testIllegalTransitions() {
        OrderDTO order = new OrderDTO(null, customerId, btc, OrderSideEnum.SELL, BigDecimal.ONE, null, null);

        assertThrows(IllegalStateException.class, () -> order.updateStatus(OrderStatusEnum.FILLED));
        order.updateStatus(OrderStatusEnum.REJECTED);
        assertThrows(IllegalStateException.class, () -> order.updateStatus(OrderStatusEnum.ACCEPTED));
    }

    @Test
    @DisplayName("Should validate mandatory fields and positive quantity")
    void testValidation() {
        assertThrows(NullPointerException.class, () -> new OrderDTO(null, null, btc, OrderSideEnum.BUY, BigDecimal.ONE, null, null));
        assertThrows(NullPointerException.class, () -> new OrderDTO(null, customerId, null, OrderSideEnum.BUY, BigDecimal.ONE, null, null));
        assertThrows(IllegalArgumentException.class, () -> new OrderDTO(null, customerId, btc, OrderSideEnum.BUY, BigDecimal.ZERO, null, null));
    }

    @Test
    @DisplayName("Equality is based on order id")
    void testEquality() {
        UUID id = UUID.randomUUID();
        OrderDTO a = new OrderDTO(id, customerId, btc, OrderSideEnum.BUY, BigDecimal.ONE, null, null);
        OrderDTO b = new OrderDTO(id, customerId, btc, OrderSideEnum.SELL, BigDecimal.TEN, null, null);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new OrderDTO(null, customerId, btc, OrderSideEnum.BUY, BigDecimal.ONE, null, null));
    }
 */
}
