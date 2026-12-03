import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.neueda.leap.src.DTOs.FilterLogHistory;
import com.neueda.leap.src.DTOs.LogResponse;
import com.neueda.leap.src.Enums.AssetClassEnum;
import com.neueda.leap.src.Enums.OrderSideEnum;
import com.neueda.leap.src.Enums.OrderStatusEnum;
import com.neueda.leap.src.Service.AdminService;
import com.neueda.leap.src.repo.HoldingsMapper;
import com.neueda.leap.src.repo.InstrumentMapper;
import com.neueda.leap.src.repo.LogMapper;
import com.neueda.leap.src.repo.MyBatisTradingRepository;
import com.neueda.leap.src.repo.TradingMapper;

import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

/**
 * Runs AdminService.filterLogs against the real SQL, using db/updatedSchema.sql and db/updatedData.sql.
 * The scripts are loaded into a throwaway schema so the application's own tables are never touched.
 * Skipped when PostgreSQL is not reachable (same DB_HOST / DB_USER / DB_PASSWORD defaults as config/application.properties).
 *
 * Seed facts relied on: one customer (id 1) with 31 orders. Instruments 16-20 are CRYPTO, 2/12/13/14/15 are EQUITY_IN,
 * 1 is AAPL and 16 is X:BTC-USD. Only FILLED orders have an executed_at; FILLED orders were executed 90, 85, 80, 72,
 * 68, 60, 55, 48, 45, 40, 36, 32, 28, 25, 21, 18, 14 and 10 days ago.
 */
class AdminServiceFilterLogsDbTest {
    private static final String SCHEMA = "filter_logs_it";
    private static final String BASE_URL = "jdbc:postgresql://"
            + env("DB_HOST", "localhost") + ":5432/goldenGooseDb";
    private static final String USER = env("DB_USER", "postgres");
    private static final String PASSWORD = env("DB_PASSWORD", "n3u3d4!");

    private static PooledDataSource dataSource;
    private static SqlSession session;
    private static AdminService adminService;

    @BeforeAll
    static void loadSeedData() throws Exception {
        try (Connection connection = DriverManager.getConnection(BASE_URL, USER, PASSWORD);
                Statement statement = connection.createStatement()) {
            statement.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
            statement.execute("CREATE SCHEMA " + SCHEMA);
        } catch (SQLException e) {
            assumeTrue(false, "PostgreSQL is not available: " + e.getMessage());
        }

        dataSource = new PooledDataSource("org.postgresql.Driver", BASE_URL + "?currentSchema=" + SCHEMA, USER, PASSWORD);
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new FileSystemResource("db/updatedSchema.sql"));
            ScriptUtils.executeSqlScript(connection, new FileSystemResource("db/updatedData.sql"));
        }

        Configuration configuration = new Configuration(
                new Environment("filter-logs-it", new JdbcTransactionFactory(), dataSource));
        configuration.addMapper(TradingMapper.class);
        configuration.addMapper(InstrumentMapper.class);
        configuration.addMapper(HoldingsMapper.class);
        configuration.addMapper(LogMapper.class);
        session = new SqlSessionFactoryBuilder().build(configuration).openSession(true);

        adminService = new AdminService(new MyBatisTradingRepository(
                session.getMapper(TradingMapper.class),
                session.getMapper(InstrumentMapper.class),
                session.getMapper(HoldingsMapper.class),
                session.getMapper(LogMapper.class)));
    }

    @AfterAll
    static void dropSchema() throws SQLException {
        if (session != null) {
            session.close();
        }
        if (dataSource != null) {
            dataSource.forceCloseAll();
            try (Connection connection = DriverManager.getConnection(BASE_URL, USER, PASSWORD);
                    Statement statement = connection.createStatement()) {
                statement.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
            }
        }
    }

    @Test
    void noFiltersReturnsEveryLogNewestFirst() {
        List<LogResponse> logs = filter(null, null, null, null, null, null, null);

        assertEquals(31, logs.size());
        assertEquals(descending(executedTimes(logs)), executedTimes(logs));
    }

    @Test
    void ascendingTrueReturnsOldestFirst() {
        List<LogResponse> logs = filter(null, null, null, null, null, null, true);

        assertEquals(31, logs.size());
        assertEquals(ascending(executedTimes(logs)), executedTimes(logs));
        assertEquals(1, logs.get(0).getOrderLogId());
    }

    @Test
    void ascendingFalseMatchesTheDefault() {
        assertEquals(ids(filter(null, null, null, null, null, null, null)),
                ids(filter(null, null, null, null, null, null, false)));
    }

    @Test
    void customerIdRestrictsToThatCustomer() {
        assertEquals(31, filter(null, null, null, 1, null, null, null).size());
        assertEquals(0, filter(null, null, null, 2, null, null, null).size());
    }

    @Test
    void sideRestrictsToBuysOrSells() {
        List<LogResponse> sells = filter(null, OrderSideEnum.SELL, null, null, null, null, null);
        List<LogResponse> buys = filter(null, OrderSideEnum.BUY, null, null, null, null, null);

        assertEquals(6, sells.size());
        assertTrue(sells.stream().allMatch(l -> l.getSide() == OrderSideEnum.SELL));
        assertEquals(25, buys.size());
        assertTrue(buys.stream().allMatch(l -> l.getSide() == OrderSideEnum.BUY));
    }

    @Test
    void startAndEndFilterOnExecutedAt() {
        List<LogResponse> logs = filter(null, null, null, null, daysAgo(50), daysAgo(20), true);

        // executed 48, 45, 40, 36, 32, 28, 25 and 21 days ago; unexecuted orders have no executed_at
        assertEquals(8, logs.size());
        assertTrue(logs.stream().allMatch(l -> l.getStatus() == OrderStatusEnum.FILLED));
        assertTrue(logs.stream().allMatch(l -> !l.getExecutedAt().before(daysAgo(50))
                && !l.getExecutedAt().after(daysAgo(20))));
    }

    @Test
    void startOrEndAloneIsOpenEnded() {
        // executed 18, 14 and 10 days ago
        assertEquals(3, filter(null, null, null, null, daysAgo(20), null, null).size());
        // executed 90, 85 and 80 days ago
        assertEquals(3, filter(null, null, null, null, null, daysAgo(79), null).size());
    }

    @Test
    void tickerRestrictsToThatInstrument() {
        // AAPL: two filled buys, a rejected sell and a submitted buy
        List<LogResponse> aapl = filter("AAPL", null, null, null, null, null, null);
        // X:BTC-USD: a filled buy and a rejected buy
        List<LogResponse> btc = filter("X:BTC-USD", null, null, null, null, null, null);

        assertEquals(4, aapl.size());
        assertTrue(aapl.stream().allMatch(l -> l.getInstrumentId() == 1));
        assertEquals(2, btc.size());
        assertTrue(btc.stream().allMatch(l -> l.getInstrumentId() == 16));
    }

    @Test
    void unknownTickerReturnsNothing() {
        assertEquals(0, filter("NOT-A-TICKER", null, null, null, null, null, null).size());
    }

    @Test
    void assetClassRestrictsToInstrumentsOfThatClass() {
        List<LogResponse> crypto = filter(null, null, AssetClassEnum.CRYPTO, null, null, null, null);
        List<LogResponse> india = filter(null, null, AssetClassEnum.EQUITY_IN, null, null, null, null);

        assertEquals(7, crypto.size());
        assertTrue(crypto.stream().allMatch(l -> l.getInstrumentId() >= 16 && l.getInstrumentId() <= 20));
        assertEquals(6, india.size());
        assertTrue(india.stream().allMatch(l -> List.of(2, 12, 13, 14, 15).contains(l.getInstrumentId())));
    }

    @Test
    void assetClassWithoutOrdersReturnsNothing() {
        assertEquals(0, filter(null, null, AssetClassEnum.FX, null, null, null, null).size());
    }

    @Test
    void tickerOutsideTheAssetClassReturnsNothing() {
        assertEquals(0, filter("AAPL", null, AssetClassEnum.CRYPTO, null, null, null, null).size());
        assertEquals(2, filter("X:BTC-USD", null, AssetClassEnum.CRYPTO, null, null, null, null).size());
    }

    @Test
    void filtersCombine() {
        // the only crypto sell is the filled X:ETH-USD sell
        List<LogResponse> logs = filter(null, OrderSideEnum.SELL, AssetClassEnum.CRYPTO, 1, daysAgo(30), null, null);

        assertEquals(1, logs.size());
        assertEquals(17, logs.get(0).getInstrumentId());
        assertEquals(OrderSideEnum.SELL, logs.get(0).getSide());
    }

    private static List<LogResponse> filter(String ticker, OrderSideEnum side, AssetClassEnum assetClass,
            Integer customerId, Timestamp start, Timestamp end, Boolean ascending) {
        return Objects.requireNonNull(adminService.filterLogs(
                new FilterLogHistory(ticker, side, assetClass, customerId, start, end, ascending)).getBody());
    }

    private static Timestamp daysAgo(int days) {
        return Timestamp.from(Instant.now().minus(Duration.ofDays(days)));
    }

    private static List<Integer> ids(List<LogResponse> logs) {
        return logs.stream().map(LogResponse::getOrderLogId).toList();
    }

    // Unexecuted orders have no executed_at, so ordering is checked on the executed ones
    private static List<Timestamp> executedTimes(List<LogResponse> logs) {
        return logs.stream().map(LogResponse::getExecutedAt).filter(Objects::nonNull).toList();
    }

    private static List<Timestamp> ascending(List<Timestamp> times) {
        return times.stream().sorted(Comparator.naturalOrder()).toList();
    }

    private static List<Timestamp> descending(List<Timestamp> times) {
        return times.stream().sorted(Comparator.reverseOrder()).toList();
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
