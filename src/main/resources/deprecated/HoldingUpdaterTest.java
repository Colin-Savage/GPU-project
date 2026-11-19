
import com.neueda.leap.src.Domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("HoldingUpdater")
public class HoldingUpdaterTest {
    private Holding holding;
    private HoldingUpdater holdingUpdater;

    @BeforeEach 
    public void setUp(){
        holding = new Holding(50.50);
        holdingUpdater= new HoldingUpdater();
    }

    @Test 
    public void buyTest(){
        holdingUpdater.applyOrder(holding, true, 20.20);
        assertEquals(70.70, holding.getQuantity());
    
        holdingUpdater.applyOrder(holding, true, 29.30);
        assertEquals(100.00, holding.getQuantity());
    }

    @Test
    public void sellTest(){
        holdingUpdater.applyOrder(holding, false, 20.20);
        assertEquals(30.30, holding.getQuantity());
    }

    @Test
    void invalidOrderTest(){
        try{
            holdingUpdater.applyOrder(holding, false, 0);
        }
        catch(Exception e){
            assertEquals(e.getClass(), IllegalArgumentException.class);
        }
        
    }

}
