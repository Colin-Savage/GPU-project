import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.neueda.leap.src.Controllers.InstrumentsController;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Service.TradingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InstrumentsControllerTest {
    private TradingService tradingService;
    private InstrumentsController instrumentsController;

    @BeforeEach
    void setUp() {
        tradingService = mock(TradingService.class);
        instrumentsController = new InstrumentsController(tradingService);
    }

    @Test
    void getAllInstrumentsReturnsServiceResponse() {
        List<InstrumentResponse> instruments = List.of(instrument(1L));
        ResponseEntity<List<InstrumentResponse>> serviceResponse = ResponseEntity.ok(instruments);
        when(tradingService.getAllInstruments()).thenReturn(serviceResponse);

        ResponseEntity<List<InstrumentResponse>> response = instrumentsController.getAllInstruments();

        assertSame(serviceResponse, response);
        verify(tradingService).getAllInstruments();
    }

    @Test
    void getAllInstrumentsReturnsEmptyList() {
        ResponseEntity<List<InstrumentResponse>> serviceResponse = ResponseEntity.ok(List.of());
        when(tradingService.getAllInstruments()).thenReturn(serviceResponse);

        ResponseEntity<List<InstrumentResponse>> response = instrumentsController.getAllInstruments();

        assertSame(serviceResponse, response);
        assertEquals(0, response.getBody().size());
        verify(tradingService).getAllInstruments();
    }

    @Test
    void getInstrumentByIdReturnsServiceResponse() {
        ResponseEntity<InstrumentResponse> serviceResponse =
                ResponseEntity.ok(instrument(1L));
        when(tradingService.getInstrumentById(1)).thenReturn(serviceResponse);

        ResponseEntity<InstrumentResponse> response = instrumentsController.getInstrumentById(1);

        assertSame(serviceResponse, response);
        verify(tradingService).getInstrumentById(1);
    }

    @Test
    void getInstrumentByIdPropagatesNotFound() {
        when(tradingService.getInstrumentById(99))
                .thenThrow(new ResourceNotFoundException("Instrument 99 not found"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> instrumentsController.getInstrumentById(99));

        assertEquals("Instrument 99 not found", exception.getMessage());
        verify(tradingService).getInstrumentById(99);
    }

    @Test
    void malformedInstrumentIdReturnsBadRequest() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(instrumentsController).build();

        mockMvc.perform(get("/instruments/not-an-id"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(tradingService);
    }

    private InstrumentResponse instrument(long id) {
        return new InstrumentResponse(id, "AAPL", AssetClassEnum.EQUITY_US);
    }
}
