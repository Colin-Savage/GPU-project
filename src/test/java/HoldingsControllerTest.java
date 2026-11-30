import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.neueda.leap.src.Controllers.HoldingsController;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Exception.IllegalOrderException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Exception.UnaffordableException;
import com.neueda.leap.src.Exception.GlobalExceptionHandler;
import com.neueda.leap.src.Service.HoldingsService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class HoldingsControllerTest {
    private HoldingsService holdingsService;
    private HoldingsController holdingsController;

    @BeforeEach
    void setUp() {
        holdingsService = mock(HoldingsService.class);
        holdingsController = new HoldingsController(holdingsService);
    }

    @Test
    void getHoldingsReturnsServiceResponse() {
        List<HoldingResponse> holdings = List.of(new HoldingResponse(1L, 2L, 3));
        ResponseEntity<List<HoldingResponse>> serviceResponse =
                ResponseEntity.ok(holdings);
        when(holdingsService.getHoldingsByUserId(1)).thenReturn(serviceResponse);

        ResponseEntity<List<HoldingResponse>> response = holdingsController.getHoldingsByUserId(1);

        assertSame(serviceResponse, response);
        verify(holdingsService).getHoldingsByUserId(1);
    }

    @Test
    void getHoldingsPropagatesMissingCustomer() {
        when(holdingsService.getHoldingsByUserId(99))
                .thenThrow(new ResourceNotFoundException("Customer 99 not found"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> holdingsController.getHoldingsByUserId(99));

        assertEquals("Customer 99 not found", exception.getMessage());
        verify(holdingsService).getHoldingsByUserId(99);
    }

    @Test
    void getHoldingReturnsServiceResponse() {
        HoldingResponse holding = new HoldingResponse(1L, 2L, 3);
        ResponseEntity<HoldingResponse> serviceResponse = ResponseEntity.ok(holding);
        when(holdingsService.getHoldingByUserIdAndInstId(1, 2)).thenReturn(serviceResponse);

        ResponseEntity<HoldingResponse> response =
                holdingsController.getHoldingByUserIdAndInstId(1, 2);

        assertSame(serviceResponse, response);
        verify(holdingsService).getHoldingByUserIdAndInstId(1, 2);
    }

    @Test
    void getHoldingPropagatesMissingInstrument() {
        when(holdingsService.getHoldingByUserIdAndInstId(1, 99))
                .thenThrow(new ResourceNotFoundException("Instrument 99 not found"));

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> holdingsController.getHoldingByUserIdAndInstId(1, 99));

        assertEquals("Instrument 99 not found", exception.getMessage());
        verify(holdingsService).getHoldingByUserIdAndInstId(1, 99);
    }

    @Test
    void getHoldingPropagatesMissingCustomer() {
        when(holdingsService.getHoldingByUserIdAndInstId(99, 2))
                .thenThrow(new ResourceNotFoundException("Customer 99 not found"));

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> holdingsController.getHoldingByUserIdAndInstId(99, 2));

        assertEquals("Customer 99 not found", exception.getMessage());
        verify(holdingsService).getHoldingByUserIdAndInstId(99, 2);
    }

    @Test
    void buyInstrumentReturnsServiceResponse() {
        OrderRequest request = buyOrder();
        LogEntry log = logEntry();
        ResponseEntity<LogEntry> serviceResponse =
                ResponseEntity.status(HttpStatus.CREATED).body(log);
        when(holdingsService.buyInstrument(request)).thenReturn(serviceResponse);

        ResponseEntity<LogEntry> response = holdingsController.buyInstrument(request);

        assertSame(serviceResponse, response);
        verify(holdingsService).buyInstrument(request);
    }

    @Test
    void buyInstrumentPropagatesInactiveAccountFailure() {
        OrderRequest request = buyOrder();
        when(holdingsService.buyInstrument(request))
                .thenThrow(new IllegalOrderException("Inactive account"));

        IllegalOrderException exception = assertThrows(
                IllegalOrderException.class, () -> holdingsController.buyInstrument(request));

        assertEquals("Inactive account", exception.getMessage());
        verify(holdingsService).buyInstrument(request);
    }

    @Test
    void buyInstrumentPropagatesNonCustomerFailure() {
        OrderRequest request = buyOrder();
        when(holdingsService.buyInstrument(request))
                .thenThrow(new IllegalOrderException("Only customers can place orders"));

        IllegalOrderException exception = assertThrows(
                IllegalOrderException.class, () -> holdingsController.buyInstrument(request));

        assertEquals("Only customers can place orders", exception.getMessage());
        verify(holdingsService).buyInstrument(request);
    }

    @Test
    void buyInstrumentPropagatesMissingInstrument() {
        OrderRequest request = buyOrder();
        when(holdingsService.buyInstrument(request))
                .thenThrow(new ResourceNotFoundException("Instrument 2 not found"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> holdingsController.buyInstrument(request));

        assertEquals("Instrument 2 not found", exception.getMessage());
        verify(holdingsService).buyInstrument(request);
    }

    @Test
    void buyInstrumentPropagatesInsufficientFunds() {
        OrderRequest request = buyOrder();
        when(holdingsService.buyInstrument(request))
                .thenThrow(new UnaffordableException("Insufficient funds"));

        UnaffordableException exception = assertThrows(
                UnaffordableException.class, () -> holdingsController.buyInstrument(request));

        assertEquals("Insufficient funds", exception.getMessage());
        verify(holdingsService).buyInstrument(request);
    }

    @Test
    void sellInstrumentReturnsServiceResponse() {
        OrderRequest request = sellOrder();
        LogEntry log = logEntry();
        ResponseEntity<LogEntry> serviceResponse =
                ResponseEntity.status(HttpStatus.CREATED).body(log);
        when(holdingsService.sellInstrument(request)).thenReturn(serviceResponse);

        ResponseEntity<LogEntry> response = holdingsController.sellInstrument(request);

        assertSame(serviceResponse, response);
        verify(holdingsService).sellInstrument(request);
    }

    @Test
    void sellInstrumentPropagatesInsufficientHoldings() {
        OrderRequest request = sellOrder();
        when(holdingsService.sellInstrument(request))
                .thenThrow(new UnaffordableException("Insufficient holdings"));

        UnaffordableException exception = assertThrows(
                UnaffordableException.class, () -> holdingsController.sellInstrument(request));

        assertEquals("Insufficient holdings", exception.getMessage());
        verify(holdingsService).sellInstrument(request);
    }

    @Test
    void buyRejectsNonPositiveOrderFields() throws Exception {
        mockMvc().perform(post("/holdings/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":0,\"instrumentId\":2,\"side\":\"BUY\",\"quantity\":1,\"price\":10}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422));

        verifyNoInteractions(holdingsService);
    }

    @Test
    void sellRejectsNonPositiveOrderFields() throws Exception {
        mockMvc().perform(post("/holdings/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"instrumentId\":2,\"side\":\"SELL\",\"quantity\":0,\"price\":10}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422));

        verifyNoInteractions(holdingsService);
    }

    @Test
    void malformedPathIdsReturnBadRequest() throws Exception {
        MockMvc mockMvc = mockMvc();

        mockMvc.perform(get("/holdings/not-an-id"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/holdings/1/not-an-id"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(holdingsService);
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.standaloneSetup(holdingsController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private OrderRequest buyOrder() {
        return new OrderRequest(1, 2, OrderSideEnum.BUY, 3, 10.0);
    }

    private OrderRequest sellOrder() {
        return new OrderRequest(1, 2, OrderSideEnum.SELL, 3, 10.0);
    }

    private LogEntry logEntry() {
        return new LogEntry(1, 2, OrderStatusEnum.ACCEPTED, OrderReasonEnum.ORDER_EXECUTED,
                OrderSideEnum.BUY, 3, null, null, 10.0);
    }
}
