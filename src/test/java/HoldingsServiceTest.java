import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogEntry;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.OrderReasonEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.IllegalOrderException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Exception.UnaffordableException;
import com.neueda.leap.src.Service.FauxnanceService;
import com.neueda.leap.src.Service.HoldingsService;
import com.neueda.leap.src.repo.TradingRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;

class HoldingsServiceTest {
    private TradingRepository repository;
    private HoldingsService holdingsService;

    @BeforeEach
    void setUp() {
        repository = mock(TradingRepository.class);
        holdingsService = new HoldingsService(repository, new FauxnanceService(), new ObjectMapper());
        when(repository.enterLog(any(LogEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void holdingsLookupsRequireExistingCustomerAndInstrument() {
        Customer customer = customer(RoleEnum.CUSTOMER, AccountStatusEnum.ACTIVE, 1000.00);
        HoldingResponse holding = new HoldingResponse(1L, 2, 3);
        when(repository.getCustomerById(1)).thenReturn(customer);
        when(repository.getInstrumentById(2)).thenReturn(instrument());
        when(repository.getHoldingsByUserId(1)).thenReturn(List.of(holding));
        when(repository.getHoldingByUserIdAndInstId(1, 2)).thenReturn(holding);

        assertEquals(List.of(holding), holdingsService.getHoldingsByUserId(1).getBody());
        assertEquals(holding, holdingsService.getHoldingByUserIdAndInstId(1, 2).getBody());
        assertThrows(ResourceNotFoundException.class, () -> holdingsService.getHoldingsByUserId(99));
        assertThrows(ResourceNotFoundException.class, () -> holdingsService.getHoldingByUserIdAndInstId(99, 2));
        assertThrows(ResourceNotFoundException.class, () -> holdingsService.getHoldingByUserIdAndInstId(1, 99));
    }

    @Test
    void validBuyUpdatesHoldingCashAndReturnsAcceptedOrderLog() {
        when(repository.getCustomerById(1)).thenReturn(customer(RoleEnum.CUSTOMER, AccountStatusEnum.ACTIVE, 1000.00));
        when(repository.getInstrumentById(2)).thenReturn(instrument());
        OrderRequest order = new OrderRequest(1, 2, OrderSideEnum.BUY, 2, 100.00);
        LogResponse logResponse = logResponse(OrderSideEnum.BUY);
        when(repository.buyInstrument(eq(order), any(LogEntry.class))).thenReturn(logResponse);

        var response = holdingsService.buyInstrument(order);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(logResponse, response.getBody());
        ArgumentCaptor<LogEntry> captor = ArgumentCaptor.forClass(LogEntry.class);
        verify(repository).buyInstrument(eq(order), captor.capture());
        assertEquals(OrderStatusEnum.ACCEPTED, captor.getValue().getStatus());
        assertEquals(OrderSideEnum.BUY, captor.getValue().getSide());
    }

    @Test
    void validSellUpdatesHoldingCashAndReturnsAcceptedOrderLog() {
        when(repository.getCustomerById(1)).thenReturn(customer(RoleEnum.CUSTOMER, AccountStatusEnum.ACTIVE, 0.00));
        when(repository.getInstrumentById(2)).thenReturn(instrument());
        when(repository.getHoldingByUserIdAndInstId(1, 2)).thenReturn(new HoldingResponse(1L, 2, 5));
        OrderRequest order = new OrderRequest(1, 2, OrderSideEnum.SELL, 3, 100.00);
        LogResponse logResponse = logResponse(OrderSideEnum.SELL);
        when(repository.sellInstrument(eq(order), any(LogEntry.class))).thenReturn(logResponse);

        var response = holdingsService.sellInstrument(order);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(logResponse, response.getBody());
        ArgumentCaptor<LogEntry> captor = ArgumentCaptor.forClass(LogEntry.class);
        verify(repository).sellInstrument(eq(order), captor.capture());
        assertEquals(OrderStatusEnum.ACCEPTED, captor.getValue().getStatus());
        assertEquals(OrderSideEnum.SELL, captor.getValue().getSide());
    }

    @Test
    void missingCustomerOrInstrumentRejectsAndLogsOrder() {
        OrderRequest order = new OrderRequest(99, 2, OrderSideEnum.BUY, 1, 10.00);
        when(repository.getCustomerById(99)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> holdingsService.buyInstrument(order));
        assertRejectedLog(OrderReasonEnum.ONE_NONEXISTENT_USER);
        verify(repository, never()).buyInstrument(any(), any());

        when(repository.getCustomerById(1)).thenReturn(customer(RoleEnum.CUSTOMER, AccountStatusEnum.ACTIVE, 1000.00));
        when(repository.getInstrumentById(99)).thenReturn(null);
        assertThrows(ResourceNotFoundException.class,
                () -> holdingsService.buyInstrument(new OrderRequest(1, 99, OrderSideEnum.BUY, 1, 10.00)));
        assertRejectedLog(OrderReasonEnum.THREEA_NONEXISTENT_ITEM);
    }

    @Test
    void inactiveOrNonCustomerAccountsCannotPlaceOrders() {
        when(repository.getInstrumentById(2)).thenReturn(instrument());
        OrderRequest order = new OrderRequest(1, 2, OrderSideEnum.BUY, 1, 10.00);

        when(repository.getCustomerById(1)).thenReturn(customer(RoleEnum.CUSTOMER, AccountStatusEnum.SUSPENDED, 1000.00));
        assertThrows(IllegalOrderException.class, () -> holdingsService.buyInstrument(order));
        assertRejectedLog(OrderReasonEnum.TWO_CUSTOMER_NOT_ACTIVE);

        verify(repository, never()).buyInstrument(any(), any());
        verify(repository, never()).deductCash(any());
    }

    @Test
    void insufficientFundsOrHoldingsRejectsOrder() {
        when(repository.getInstrumentById(2)).thenReturn(instrument());
        when(repository.getCustomerById(1)).thenReturn(customer(RoleEnum.CUSTOMER, AccountStatusEnum.ACTIVE, 50.00));
        OrderRequest buy = new OrderRequest(1, 2, OrderSideEnum.BUY, 1, 100.00);

        assertThrows(UnaffordableException.class, () -> holdingsService.buyInstrument(buy));
        assertRejectedLog(OrderReasonEnum.SIX_INSUFFICIENT_FUNDS);

        when(repository.getCustomerById(1)).thenReturn(customer(RoleEnum.CUSTOMER, AccountStatusEnum.ACTIVE, 50.00));
        when(repository.getHoldingByUserIdAndInstId(1, 2)).thenReturn(new HoldingResponse(1L, 2, 1));
        OrderRequest sell = new OrderRequest(1, 2, OrderSideEnum.SELL, 2, 100.00);
        assertThrows(UnaffordableException.class, () -> holdingsService.sellInstrument(sell));
        assertRejectedLog(OrderReasonEnum.SEVEN_INSUFFICIENT_HOLDINGS);

        verify(repository, never()).deductCash(any());
        verify(repository, never()).addCash(any());
    }

    private void assertRejectedLog(OrderReasonEnum reason) {
        ArgumentCaptor<LogEntry> captor = ArgumentCaptor.forClass(LogEntry.class);
        verify(repository, org.mockito.Mockito.atLeastOnce()).enterLog(captor.capture());
        LogEntry lastLog = captor.getAllValues().get(captor.getAllValues().size() - 1);
        assertEquals(OrderStatusEnum.REJECTED, lastLog.getStatus());
        assertEquals(reason, lastLog.getReason());
        assertNotNull(lastLog.getSubmittedAt());
    }

    private LogResponse logResponse(OrderSideEnum side) {
        Timestamp now = Timestamp.from(Instant.now());
        return new LogResponse(1, 1, 2, OrderStatusEnum.FILLED, null,
                side, 2, now, now, 100.00);
    }

    private Customer customer(RoleEnum role, AccountStatusEnum status, Double cash) {
        return new Customer(1, "Ada", "Lovelace", "ada@example.com", "password",
                role, cash, null, status);
    }

    private InstrumentResponse instrument() {
        return new InstrumentResponse(2, "ABC", AssetClassEnum.EQUITY_US);
    }
}