import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.util.List;

import com.neueda.leap.src.DTOs.FilterLogHistory;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Service.AdminService;
import com.neueda.leap.src.repo.TradingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** Instrument ids and symbols mirror db/updatedData.sql (ids 1-20). */
class AdminServiceFilterLogsTest {
    private TradingRepository repository;
    private AdminService adminService;
    private List<LogResponse> repositoryLogs;

    @BeforeEach
    void setUp() {
        repository = mock(TradingRepository.class);
        adminService = new AdminService(repository);
        repositoryLogs = List.of();

        when(repository.getAllInstruments()).thenReturn(seededInstruments());
        when(repository.getInstrumentBySymbol("AAPL"))
                .thenReturn(new InstrumentResponse(1, "AAPL", AssetClassEnum.EQUITY_US));
        when(repository.getInstrumentBySymbol("X:BTC-USD"))
                .thenReturn(new InstrumentResponse(16, "X:BTC-USD", AssetClassEnum.CRYPTO));
        when(repository.filterLogs(any(), any(), any(), any(), any(), anyBoolean())).thenReturn(repositoryLogs);
    }

    @Test
    void nullFiltersAreNotAppliedAndOrderDefaultsToDescending() {
        ResponseEntity<List<LogResponse>> response = adminService.filterLogs(filter(null, null, null, null, null, null, null));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(repositoryLogs, response.getBody());
        verify(repository).filterLogs(null, null, null, null, null, false);
        verify(repository, never()).getInstrumentBySymbol(any());
        verify(repository, never()).getAllInstruments();
    }

    @Test
    void scalarFiltersArePassedThrough() {
        Timestamp start = Timestamp.valueOf("2026-01-01 00:00:00");
        Timestamp end = Timestamp.valueOf("2026-02-01 00:00:00");

        adminService.filterLogs(filter(null, OrderSideEnum.SELL, null, 1, start, end, true));

        verify(repository).filterLogs(1, OrderSideEnum.SELL, start, end, null, true);
    }

    @Test
    void tickerIsResolvedToItsInstrumentId() {
        adminService.filterLogs(filter("X:BTC-USD", null, null, null, null, null, null));

        verify(repository).filterLogs(null, null, null, null, List.of(16), false);
    }

    @Test
    void assetClassIsResolvedToAllMatchingInstrumentIds() {
        adminService.filterLogs(filter(null, null, AssetClassEnum.CRYPTO, null, null, null, null));

        verify(repository).filterLogs(null, null, null, null, List.of(16, 17, 18, 19, 20), false);
    }

    @Test
    void tickerAndAssetClassMustBothMatch() {
        adminService.filterLogs(filter("X:BTC-USD", null, AssetClassEnum.CRYPTO, null, null, null, null));

        verify(repository).filterLogs(null, null, null, null, List.of(16), false);
    }

    @Test
    void unknownTickerReturnsNothingWithoutQueryingLogs() {
        ResponseEntity<List<LogResponse>> response = adminService.filterLogs(filter("NOPE", null, null, null, null, null, null));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(), response.getBody());
        verify(repository, never()).filterLogs(any(), any(), any(), any(), any(), anyBoolean());
    }

    @Test
    void tickerOutsideTheRequestedAssetClassReturnsNothingWithoutQueryingLogs() {
        ResponseEntity<List<LogResponse>> response =
                adminService.filterLogs(filter("AAPL", null, AssetClassEnum.CRYPTO, null, null, null, null));

        assertEquals(List.of(), response.getBody());
        verify(repository, never()).filterLogs(any(), any(), any(), any(), any(), anyBoolean());
    }

    @Test
    void assetClassWithNoInstrumentsReturnsNothingWithoutQueryingLogs() {
        ResponseEntity<List<LogResponse>> response =
                adminService.filterLogs(filter(null, null, AssetClassEnum.FX, null, null, null, null));

        assertEquals(List.of(), response.getBody());
        verify(repository, never()).filterLogs(any(), any(), any(), any(), any(), anyBoolean());
    }

    private FilterLogHistory filter(String ticker, OrderSideEnum side, AssetClassEnum assetClass,
            Integer customerId, Timestamp start, Timestamp end, Boolean ascending) {
        return new FilterLogHistory(ticker, side, assetClass, customerId, start, end, ascending);
    }

    private List<InstrumentResponse> seededInstruments() {
        return List.of(
                new InstrumentResponse(1, "AAPL", AssetClassEnum.EQUITY_US),
                new InstrumentResponse(2, "RELIANCE.NS", AssetClassEnum.EQUITY_IN),
                new InstrumentResponse(3, "MSFT", AssetClassEnum.EQUITY_US),
                new InstrumentResponse(12, "TCS.NS", AssetClassEnum.EQUITY_IN),
                new InstrumentResponse(16, "X:BTC-USD", AssetClassEnum.CRYPTO),
                new InstrumentResponse(17, "X:ETH-USD", AssetClassEnum.CRYPTO),
                new InstrumentResponse(18, "X:SOL-USD", AssetClassEnum.CRYPTO),
                new InstrumentResponse(19, "X:ADA-USD", AssetClassEnum.CRYPTO),
                new InstrumentResponse(20, "X:DOT-USD", AssetClassEnum.CRYPTO));
    }
}
