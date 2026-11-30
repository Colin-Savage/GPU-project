import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.neueda.leap.src.Controllers.OrderLogController;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Service.LogService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class OrderLogControllerTest {
    private LogService logService;
    private OrderLogController orderLogController;

    @BeforeEach
    void setUp() {
        logService = mock(LogService.class);
        orderLogController = new OrderLogController(logService);
    }

    @Test
    void getUserHistoryReturnsServiceResponse() {
        List<LogResponse> history = List.of(logResponse());
        ResponseEntity<List<LogResponse>> serviceResponse = ResponseEntity.ok(history);
        when(logService.getUserHistory(1)).thenReturn(serviceResponse);

        ResponseEntity<List<LogResponse>> response = orderLogController.getUserHistory(1);

        assertSame(serviceResponse, response);
        verify(logService).getUserHistory(1);
    }

    @Test
    void getUserHistoryReturnsEmptyHistory() {
        ResponseEntity<List<LogResponse>> serviceResponse = ResponseEntity.ok(List.of());
        when(logService.getUserHistory(1)).thenReturn(serviceResponse);

        ResponseEntity<List<LogResponse>> response = orderLogController.getUserHistory(1);

        assertSame(serviceResponse, response);
        verify(logService).getUserHistory(1);
    }

    @Test
    void getUserHistoryPropagatesMissingCustomer() {
        when(logService.getUserHistory(99))
                .thenThrow(new ResourceNotFoundException("No user with that id"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> orderLogController.getUserHistory(99));

        assertEquals("No user with that id", exception.getMessage());
        verify(logService).getUserHistory(99);
    }

    @Test
    void malformedCustomerIdReturnsBadRequest() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(orderLogController).build();

        mockMvc.perform(get("/logs/history/not-an-id"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(logService);
    }

    private LogResponse logResponse() {
        Timestamp now = Timestamp.from(Instant.now());
        return new LogResponse(1, 1, 2, OrderStatusEnum.FILLED, OrderReasonEnum.ORDER_EXECUTED,
                OrderSideEnum.BUY, 3, now, now, 10.0);
    }
}
