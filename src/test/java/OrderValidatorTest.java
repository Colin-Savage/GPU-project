

import com.neueda.leap.src.Domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OrderValidatorTest {
    
    private OrderValidator orderValidator;

    @BeforeEach 
    public void setUp(){
        orderValidator = new OrderValidator();
    }

    @Test 
    public void successfulOrderTest(){
        OrderRequest goodRequest = new OrderRequest(20, 50, true);
        assertTrue(orderValidator.validate(goodRequest, 0, 5000, 25000).isValid());
    }

    @Test 
    public void badQuantityPriceTest(){
        OrderRequest badQuantityRequest = new OrderRequest(0, 20, true);
        OrderRequest badPriceRequest = new OrderRequest(10, 0, true);
        assertFalse(orderValidator.validate(badPriceRequest, 0, 50000, 75000).isValid());
        assertFalse(orderValidator.validate(badQuantityRequest, 0, 0, 0).isValid());
    }

    @Test 
    public void badCurrHoldingRiskTest(){
        OrderRequest tooLarge = new OrderRequest(20, 50, false);
        OrderRequest tooRisky = new OrderRequest(20, 50, true);
        assertFalse(orderValidator.validate(tooLarge, 15, 5000, 750000).isValid());
        assertFalse(orderValidator.validate(tooRisky,20,0,500).isValid());
    }
}
