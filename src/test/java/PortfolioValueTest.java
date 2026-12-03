import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neueda.leap.src.Controllers.HoldingsController;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.HoldingResponse;
import com.neueda.leap.src.DTOs.InstrumentResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.FauxnanceException;
import com.neueda.leap.src.Exception.GlobalExceptionHandler;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.Service.FauxnanceService;
import com.neueda.leap.src.Service.HoldingsService;
import com.neueda.leap.src.repo.TradingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

// Covers GET /holdings/value/{userId}. FauxnanceService is mocked, so no external API call is made.
class PortfolioValueTest {

    @Nested
    class Controller {
        private HoldingsService holdingsService;
        private HoldingsController holdingsController;

        @BeforeEach
        void setUp() {
            holdingsService = mock(HoldingsService.class);
            holdingsController = new HoldingsController(holdingsService);
        }

        @Test
        void returnsServiceResponse() {
            ResponseEntity<Double> serviceResponse = ResponseEntity.ok(1234.5);
            when(holdingsService.getPortfolioValue(1)).thenReturn(serviceResponse);

            assertSame(serviceResponse, holdingsController.getPortfolioValue(1));
            verify(holdingsService).getPortfolioValue(1);
        }

        @Test
        void propagatesMissingCustomer() {
            when(holdingsService.getPortfolioValue(99))
                    .thenThrow(new ResourceNotFoundException("Customer 99 not found"));

            ResourceNotFoundException exception = assertThrows(
                    ResourceNotFoundException.class, () -> holdingsController.getPortfolioValue(99));

            assertEquals("Customer 99 not found", exception.getMessage());
        }

        @Test
        void mapsRequestToServiceAndSerializesValue() throws Exception {
            when(holdingsService.getPortfolioValue(1)).thenReturn(ResponseEntity.ok(1234.5));

            mockMvc().perform(get("/holdings/value/1"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("1234.5"));
        }

        @Test
        void missingCustomerReturnsNotFound() throws Exception {
            when(holdingsService.getPortfolioValue(99))
                    .thenThrow(new ResourceNotFoundException("Customer 99 not found"));

            mockMvc().perform(get("/holdings/value/99"))
                    .andExpect(status().isNotFound());
        }

        @Test
        void fauxnanceFailureReturnsServiceUnavailableWithMessage() throws Exception {
            when(holdingsService.getPortfolioValue(1))
                    .thenThrow(new FauxnanceException("Unable to retrieve quotes from Fauxnance"));

            mockMvc().perform(get("/holdings/value/1"))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(content().string("Unable to retrieve quotes from Fauxnance"));
        }

        @Test
        void zeroValueIsReturnedAsOkResponse() throws Exception {
            when(holdingsService.getPortfolioValue(1)).thenReturn(ResponseEntity.ok(0.0));

            mockMvc().perform(get("/holdings/value/1"))
                    .andExpect(status().isOk())
                    .andExpect(content().string("0.0"));
        }

        @Test
        void malformedUserIdReturnsBadRequest() throws Exception {
            mockMvc().perform(get("/holdings/value/not-an-id"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(holdingsService);
        }

        private MockMvc mockMvc() {
            return MockMvcBuilders.standaloneSetup(holdingsController)
                    .setControllerAdvice(new GlobalExceptionHandler())
                    .build();
        }
    }

    @Nested
    class Service {
        private TradingRepository repository;
        private FauxnanceService fauxnanceService;
        private HoldingsService holdingsService;

        @BeforeEach
        void setUp() {
            repository = mock(TradingRepository.class);
            fauxnanceService = mock(FauxnanceService.class);
            holdingsService = new HoldingsService(repository, fauxnanceService, new ObjectMapper());
            when(repository.getCustomerById(1)).thenReturn(customer());
        }

        @Test
        void valuesSingleHoldingAtSimulatedQuote() {
            stubHolding(2, "ABC", 4);
            stubQuotes(quotesJson(quote("ABC", 150.5)));

            ResponseEntity<Double> response = holdingsService.getPortfolioValue(1);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(602.0, response.getBody(), 0.0001);
            verify(fauxnanceService).quotes("ABC");
        }

        @Test
        void sumsMultipleHoldingsAndRequestsAllSymbols() {
            stubHolding(2, "ABC", 4);
            stubHolding(3, "XYZ", 10);
            when(repository.getHoldingsByUserId(1))
                    .thenReturn(List.of(new HoldingResponse(1L, 2, 4), new HoldingResponse(1L, 3, 10)));
            stubQuotes(quotesJson(quote("ABC", 100.0), quote("XYZ", 2.5)));

            ResponseEntity<Double> response = holdingsService.getPortfolioValue(1);

            assertEquals(425.0, response.getBody(), 0.0001);
            verify(fauxnanceService).quotes("ABC,XYZ");
        }

        @Test
        void emptyQuoteListThrowsFauxnanceException() {
            stubHolding(2, "ABC", 4);
            stubQuotes("{\"data\":{\"quotes\":[]}}");

            assertThrows(FauxnanceException.class, () -> holdingsService.getPortfolioValue(1));
        }

        @Test
        void missingQuotesFieldThrowsFauxnanceException() {
            stubHolding(2, "ABC", 4);
            stubQuotes("{\"data\":{}}");

            assertThrows(FauxnanceException.class, () -> holdingsService.getPortfolioValue(1));
        }

        @Test
        void missingHoldingInstrumentThrowsNotFound() {
            when(repository.getHoldingsByUserId(1)).thenReturn(List.of(new HoldingResponse(1L, 7, 1)));
            when(repository.getInstrumentById(7)).thenReturn(null);

            assertThrows(ResourceNotFoundException.class, () -> holdingsService.getPortfolioValue(1));
            verifyNoInteractions(fauxnanceService);
        }

        @Test
        void missingCustomerThrowsNotFoundWithoutCallingQuoteApi() {
            when(repository.getCustomerById(99)).thenReturn(null);

            assertThrows(ResourceNotFoundException.class, () -> holdingsService.getPortfolioValue(99));

            verifyNoInteractions(fauxnanceService);
        }

        @Test
        void customerWithoutHoldingsHasZeroValueWithoutCallingQuoteApi() {
            when(repository.getHoldingsByUserId(1)).thenReturn(List.of());

            ResponseEntity<Double> response = holdingsService.getPortfolioValue(1);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(0.0, response.getBody());
            verifyNoInteractions(fauxnanceService);
        }

        @Test
        void quoteApiFailureThrowsFauxnanceExceptionWithCause() {
            stubHolding(2, "ABC", 4);
            RuntimeException failure = new RuntimeException("API unavailable");
            when(fauxnanceService.quotes(anyString())).thenThrow(failure);

            FauxnanceException exception = assertThrows(
                    FauxnanceException.class, () -> holdingsService.getPortfolioValue(1));

            assertSame(failure, exception.getCause());
        }

        @Test
        void nullQuoteResponseThrowsFauxnanceException() {
            stubHolding(2, "ABC", 4);
            when(fauxnanceService.quotes(anyString())).thenAnswer(invocation -> null);

            assertThrows(FauxnanceException.class, () -> holdingsService.getPortfolioValue(1));
        }

        @Test
        void malformedQuoteJsonThrowsFauxnanceException() {
            stubHolding(2, "ABC", 4);
            stubQuotes("{not json");

            assertThrows(FauxnanceException.class, () -> holdingsService.getPortfolioValue(1));
        }

        @Test
        void quoteForUnknownSymbolThrowsFauxnanceException() {
            stubHolding(2, "ABC", 4);
            stubQuotes(quotesJson(quote("UNKNOWN", 10.0)));
            when(repository.getInstrumentBySymbol("UNKNOWN")).thenReturn(null);

            assertThrows(FauxnanceException.class, () -> holdingsService.getPortfolioValue(1));
        }

        @Test
        void quoteForSymbolNotHeldThrowsFauxnanceException() {
            stubHolding(2, "ABC", 4);
            stubQuotes(quotesJson(quote("XYZ", 10.0)));
            when(repository.getInstrumentBySymbol("XYZ"))
                    .thenReturn(new InstrumentResponse(3, "XYZ", AssetClassEnum.EQUITY_US));
            when(repository.getHoldingByUserIdAndInstId(1, 3)).thenReturn(null);

            assertThrows(FauxnanceException.class, () -> holdingsService.getPortfolioValue(1));
        }

        private void stubHolding(int instrumentId, String symbol, int quantity) {
            HoldingResponse holding = new HoldingResponse(1L, instrumentId, quantity);
            InstrumentResponse instrument = new InstrumentResponse(instrumentId, symbol, AssetClassEnum.EQUITY_US);
            when(repository.getHoldingsByUserId(1)).thenReturn(List.of(holding));
            when(repository.getInstrumentById(instrumentId)).thenReturn(instrument);
            when(repository.getInstrumentBySymbol(symbol)).thenReturn(instrument);
            when(repository.getHoldingByUserIdAndInstId(1, instrumentId)).thenReturn(holding);
        }

        private void stubQuotes(String json) {
            ResponseEntity<String> body = ResponseEntity.ok(json);
            when(fauxnanceService.quotes(anyString())).thenAnswer(invocation -> body);
        }

        private String quote(String symbol, double price) {
            return "{\"quote\":{\"symbol\":\"" + symbol + "\",\"price\":" + price + "}}";
        }

        private String quotesJson(String... quotes) {
            return "{\"data\":{\"quotes\":[" + String.join(",", quotes) + "]}}";
        }

        private Customer customer() {
            return new Customer(1, "Ada", "Lovelace", "ada@example.com", "test-password",
                    RoleEnum.CUSTOMER, 10000.00, Timestamp.from(Instant.now()), AccountStatusEnum.ACTIVE);
        }
    }
}
