import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Service.LogService;
import com.neueda.leap.src.Service.TradingService;
import com.neueda.leap.src.repo.TradingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class TradingAndLogServiceTest {
    private TradingRepository repository;
    private TradingService tradingService;
    private LogService logService;

    @BeforeEach
    void setUp() {
        repository = mock(TradingRepository.class);
        tradingService = new TradingService(repository);
        logService = new LogService(repository);
    }

    @Test
    void instrumentListAndLookupReturnRepositoryResults() {
        InstrumentResponse instrument = new InstrumentResponse(5L, "ABC", AssetClassEnum.EQUITY_US);
        List<InstrumentResponse> instruments = List.of(instrument);
        when(repository.getAllInstruments()).thenReturn(instruments);
        when(repository.getInstrumentById(5)).thenReturn(instrument);

        assertEquals(HttpStatus.OK, tradingService.getAllInstruments().getStatusCode());
        assertEquals(instruments, tradingService.getAllInstruments().getBody());
        assertEquals(instrument, tradingService.getInstrumentById(5).getBody());
    }

    @Test
    void missingInstrumentIsRejected() {
        when(repository.getInstrumentById(999)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> tradingService.getInstrumentById(999));
    }

    @Test
    void userHistoryRequiresAnExistingCustomer() {
        Customer customer = new Customer(1, "Ada", "Lovelace", "ada@example.com", "password",
                RoleEnum.CUSTOMER, 10000.00, null, AccountStatusEnum.ACTIVE);
        List<LogResponse> history = List.of();
        when(repository.getCustomerById(1)).thenReturn(customer);
        when(repository.getUserHistory(1)).thenReturn(history);

        assertEquals(HttpStatus.OK, logService.getUserHistory(1).getStatusCode());
        assertEquals(history, logService.getUserHistory(1).getBody());

        when(repository.getCustomerById(999)).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> logService.getUserHistory(999));
    }
}