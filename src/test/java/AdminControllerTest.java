import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.neueda.leap.src.Controllers.AdminController;
import com.neueda.leap.src.DTOs.ChangeAccountStatusRequest;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.GlobalExceptionHandler;
import com.neueda.leap.src.Exception.IllegalOrderException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Exception.UnaffordableException;
import com.neueda.leap.src.Service.AdminService;
import com.neueda.leap.src.Service.HoldingsService;
import com.neueda.leap.src.Service.LogService;
import com.neueda.leap.src.Service.UsersService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminControllerTest {
    private UsersService usersService;
    private HoldingsService holdingsService;
    private LogService logService;
    private AdminService adminService;
    private AdminController adminController;

    @BeforeEach
    void setUp() {
        usersService = mock(UsersService.class);
        holdingsService = mock(HoldingsService.class);
        logService = mock(LogService.class);
        adminService = mock(AdminService.class);
        adminController = new AdminController(usersService, holdingsService, logService, adminService);
    }

    @Test
    void getAllCustomersReturnsCustomersWithOkStatus() {
        List<Customer> customers = List.of(customer(1));
        when(adminService.getAllCustomers()).thenReturn(customers);

        ResponseEntity<List<Customer>> response = adminController.getAllCustomers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(customers, response.getBody());
        verify(adminService).getAllCustomers();
    }

    @Test
    void getAllHoldingsReturnsServiceResponse() {
        ResponseEntity<List<HoldingResponse>> serviceResponse =
                ResponseEntity.ok(List.of(new HoldingResponse(1L, 2L, 3)));
        when(adminService.getAllHoldings()).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.getAllHoldings());
        verify(adminService).getAllHoldings();
    }

    @Test
    void getHoldingsByUserIdReturnsServiceResponse() {
        ResponseEntity<List<HoldingResponse>> serviceResponse =
                ResponseEntity.ok(List.of(new HoldingResponse(1L, 2L, 3)));
        when(holdingsService.getHoldingsByUserId(1)).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.getHoldingsByUserId(1));
        verify(holdingsService).getHoldingsByUserId(1);
    }

    @Test
    void getHoldingsByUserIdPropagatesMissingCustomer() {
        when(holdingsService.getHoldingsByUserId(99))
                .thenThrow(new ResourceNotFoundException("Customer 99 not found"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> adminController.getHoldingsByUserId(99));

        assertEquals("Customer 99 not found", exception.getMessage());
    }

    @Test
    void getHoldingByUserIdAndInstIdReturnsServiceResponse() {
        ResponseEntity<HoldingResponse> serviceResponse =
                ResponseEntity.ok(new HoldingResponse(1L, 2L, 3));
        when(holdingsService.getHoldingByUserIdAndInstId(1, 2)).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.getHoldingByUserIdAndInstId(1, 2));
        verify(holdingsService).getHoldingByUserIdAndInstId(1, 2);
    }

    @Test
    void getHoldingByUserIdAndInstIdPropagatesMissingInstrument() {
        when(holdingsService.getHoldingByUserIdAndInstId(1, 99))
                .thenThrow(new ResourceNotFoundException("Instrument 99 not found"));

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> adminController.getHoldingByUserIdAndInstId(1, 99));

        assertEquals("Instrument 99 not found", exception.getMessage());
    }

    @Test
    void getUserHistoryReturnsServiceResponse() {
        ResponseEntity<List<LogResponse>> serviceResponse = ResponseEntity.ok(List.of(logResponse()));
        when(logService.getUserHistory(1)).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.getUserHistory(1));
        verify(logService).getUserHistory(1);
    }

    @Test
    void getUserHistoryPropagatesMissingCustomer() {
        when(logService.getUserHistory(99))
                .thenThrow(new ResourceNotFoundException("No user with that id"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> adminController.getUserHistory(99));

        assertEquals("No user with that id", exception.getMessage());
    }

    @Test
    void getAllLogsReturnsServiceResponse() {
        ResponseEntity<List<LogResponse>> serviceResponse = ResponseEntity.ok(List.of(logResponse()));
        when(adminService.getAllLogs()).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.getAllLogs());
        verify(adminService).getAllLogs();
    }

    @Test
    void changeAccountStatusReturnsServiceResponse() {
        ChangeAccountStatusRequest request = new ChangeAccountStatusRequest(1, AccountStatusEnum.SUSPENDED);
        ResponseEntity<Customer> serviceResponse = ResponseEntity.ok(customer(1));
        when(adminService.changeAccountStatus(request)).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.changeAccountStatus(request));
        verify(adminService).changeAccountStatus(request);
    }

    @Test
    void changeAccountStatusPropagatesMissingCustomer() {
        ChangeAccountStatusRequest request = new ChangeAccountStatusRequest(99, AccountStatusEnum.CLOSED);
        when(adminService.changeAccountStatus(request))
                .thenThrow(new ResourceNotFoundException("Customer 99 not found"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> adminController.changeAccountStatus(request));

        assertEquals("Customer 99 not found", exception.getMessage());
    }

    @Test
    void changeAccountStatusPropagatesNonPositiveUserId() {
        ChangeAccountStatusRequest request = new ChangeAccountStatusRequest(0, AccountStatusEnum.ACTIVE);
        when(adminService.changeAccountStatus(request))
                .thenThrow(new IllegalArgumentException("Cannot have negative userId"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class, () -> adminController.changeAccountStatus(request));

        assertEquals("Cannot have negative userId", exception.getMessage());
    }

    @Test
    void buyInstrumentReturnsServiceResponse() {
        OrderRequest request = new OrderRequest(1, 2, OrderSideEnum.BUY, 3, 10.0);
        ResponseEntity<LogEntry> serviceResponse =
                ResponseEntity.status(HttpStatus.CREATED).body(logEntry(OrderSideEnum.BUY));
        when(holdingsService.buyInstrument(request)).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.buyInstrument(request));
        verify(holdingsService).buyInstrument(request);
    }

    @Test
    void buyInstrumentPropagatesInsufficientFunds() {
        OrderRequest request = new OrderRequest(1, 2, OrderSideEnum.BUY, 3, 10.0);
        when(holdingsService.buyInstrument(request))
                .thenThrow(new UnaffordableException("Insufficient funds"));

        UnaffordableException exception = assertThrows(
                UnaffordableException.class, () -> adminController.buyInstrument(request));

        assertEquals("Insufficient funds", exception.getMessage());
    }

    @Test
    void buyInstrumentPropagatesIllegalOrder() {
        OrderRequest request = new OrderRequest(1, 2, OrderSideEnum.BUY, 3, 10.0);
        when(holdingsService.buyInstrument(request))
                .thenThrow(new IllegalOrderException("Inactive account"));

        IllegalOrderException exception = assertThrows(
                IllegalOrderException.class, () -> adminController.buyInstrument(request));

        assertEquals("Inactive account", exception.getMessage());
    }

    @Test
    void sellInstrumentReturnsServiceResponse() {
        OrderRequest request = new OrderRequest(1, 2, OrderSideEnum.SELL, 3, 10.0);
        ResponseEntity<LogEntry> serviceResponse =
                ResponseEntity.status(HttpStatus.CREATED).body(logEntry(OrderSideEnum.SELL));
        when(holdingsService.sellInstrument(request)).thenReturn(serviceResponse);

        assertSame(serviceResponse, adminController.sellInstrument(request));
        verify(holdingsService).sellInstrument(request);
    }

    @Test
    void sellInstrumentPropagatesInsufficientHoldings() {
        OrderRequest request = new OrderRequest(1, 2, OrderSideEnum.SELL, 3, 10.0);
        when(holdingsService.sellInstrument(request))
                .thenThrow(new UnaffordableException("Insufficient holdings"));

        UnaffordableException exception = assertThrows(
                UnaffordableException.class, () -> adminController.sellInstrument(request));

        assertEquals("Insufficient holdings", exception.getMessage());
    }

    @Test
    void buyAndSellRejectNonPositiveOrderFields() throws Exception {
        MockMvc mockMvc = mockMvc();

        mockMvc.perform(post("/admin/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"instrumentId\":-2,\"side\":\"BUY\",\"quantity\":1,\"price\":10}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422));
        mockMvc.perform(post("/admin/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"instrumentId\":2,\"side\":\"SELL\",\"quantity\":0,\"price\":10}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422));
        mockMvc.perform(post("/admin/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"instrumentId\":2,\"side\":\"BUY\",\"quantity\":1,\"price\":0}"))
                .andExpect(status().isUnprocessableEntity());

        verifyNoInteractions(holdingsService);
    }

    @Test
    void buyAndSellRejectMalformedOrMissingBody() throws Exception {
        MockMvc mockMvc = mockMvc();

        mockMvc.perform(post("/admin/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/admin/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"instrumentId\":2,\"side\":\"HOLD\",\"quantity\":1,\"price\":10}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/admin/buy")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(holdingsService);
    }

    @Test
    void changeStatusRejectsMalformedInvalidOrMissingBody() throws Exception {
        MockMvc mockMvc = mockMvc();

        mockMvc.perform(put("/admin/change-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/admin/change-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"status\":\"DELETED\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/admin/change-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"abc\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/admin/change-status")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(adminService);
    }

    @Test
    void changeStatusAcceptsValidBody() throws Exception {
        when(adminService.changeAccountStatus(new ChangeAccountStatusRequest(1, AccountStatusEnum.SUSPENDED)))
                .thenReturn(ResponseEntity.ok(customer(1)));

        mockMvc().perform(put("/admin/change-status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    void malformedPathIdsReturnBadRequest() throws Exception {
        MockMvc mockMvc = mockMvc();

        mockMvc.perform(get("/admin/not-an-id")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/1/not-an-id")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/admin/history/not-an-id")).andExpect(status().isBadRequest());

        verifyNoInteractions(holdingsService, logService);
    }

    private MockMvc mockMvc() {
        return MockMvcBuilders.standaloneSetup(adminController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Customer customer(int id) {
        return new Customer(id, "Ada", "Lovelace", "ada@example.com", "test-password",
                RoleEnum.CUSTOMER, 10000.00, Timestamp.from(Instant.now()), AccountStatusEnum.ACTIVE);
    }

    private LogEntry logEntry(OrderSideEnum side) {
        return new LogEntry(1, 2, OrderStatusEnum.ACCEPTED, OrderReasonEnum.ORDER_EXECUTED,
                side, 3, null, null, 10.0);
    }

    private LogResponse logResponse() {
        Timestamp now = Timestamp.from(Instant.now());
        return new LogResponse(1, 1, 2, OrderStatusEnum.FILLED, OrderReasonEnum.ORDER_EXECUTED,
                OrderSideEnum.BUY, 3, now, now, 10.0);
    }
}
