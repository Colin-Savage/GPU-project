
import com.neueda.leap.src.Domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HoldingTest {
    private Holding holding;

    
    @Test 
    public void ConstructorAdjustTest(){
        holding = new Holding(10);
        holding.adjust(10);
        assertEquals(holding.getQuantity(), 20.0);
        holding.adjust(-5);
        assertEquals(holding.getQuantity(), 15.0);
    }

    @Test 
    public void badConstructorTest(){
        try{
            holding = new Holding(-10);
        }
        catch(Exception e){
            assertEquals(e.getClass(), IllegalArgumentException.class);
        }
    }
}

