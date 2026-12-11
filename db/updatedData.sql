-- ==========================================
-- 1. USERS
-- main test user, jamie lee, password: pass (it is hashed using bcrypt)
-- ==========================================
INSERT INTO users (
    first_name, last_name, email, user_password, user_role, cash
) VALUES
    ('Jamie', 'Lee', 'jamie.lee@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 25450.75000000),
    ('Hugo', 'Stigletz', 'hugo@gmail.com', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 10000),
    ('Bobbart', 'Goggert', 'bob@gmail.com', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 10000),
    ('Stacy', 'Sheep', 'stacy@gmail.com', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 10000),
    ('Joe', 'Bart', 'joe.bart@gmail.com', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 10000),
    ('Support', 'Employee', 'support@support.com', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'SUPPORT', NULL),
    ('Compliance', 'Employee', 'compliance@compliance.com', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'COMPLIANCE', NULL),
    ('Commercial', 'Employee', 'commercial@commercial.com', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'COMMERCIAL', NULL),
    ('Priya', 'Nair', 'priya.nair@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 82000.00000000),
    ('Marcus', 'Johnson', 'marcus.johnson@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 140500.00000000),
    ('Elena', 'Petrova', 'elena.petrova@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 31250.50000000),
    ('Daniel', 'Okafor', 'daniel.okafor@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 18900.00000000),
    ('Sofia', 'Alvarez', 'sofia.alvarez@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 47300.25000000),
    ('Kenji', 'Tanaka', 'kenji.tanaka@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 9800.00000000),
    ('Alex', 'Chen', 'alex.chen@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'SUPPORT', NULL),
    ('Riley', 'Brooks', 'riley.brooks@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'COMPLIANCE', NULL);


-- Stagger sign-up dates so the "New clients" chart varies by range (ids 2, 9 and 10 are not customers).
-- Jamie is backdated to match her orders, which start 90 days ago.
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '20 days'  WHERE user_id = 1;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '6 days 23 hours' WHERE user_id = 2;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '6 days 22 hours' WHERE user_id = 3;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '6 days 12 hours' WHERE user_id = 4;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '6 days 20 hours' WHERE user_id = 5;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '6 days 12 hours' WHERE user_id = 6;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '6 days 22 hours' WHERE user_id = 7;
UPDATE users SET created_at = date_trunc('day', CURRENT_TIMESTAMP) + (CURRENT_TIMESTAMP - date_trunc('day', CURRENT_TIMESTAMP)) * 0.10 WHERE user_id = 8;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '2 days'          WHERE user_id = 9;
UPDATE users SET created_at = CURRENT_TIMESTAMP - INTERVAL '20 hours'        WHERE user_id = 10;

-- ==========================================
-- 2. INSTRUMENTS (generated from scripts/symbols.json; IDs the symbols used by the holdings/orders seeds)
-- ==========================================
INSERT INTO instruments (symbol, instrument_name, asset_class, exchange, currency, tradable) VALUES
    ('AAPL', 'Apple Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('RELIANCE.NS', 'Reliance Industries Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('MSFT', 'Microsoft Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('GOOGL', 'Alphabet Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AMZN', 'Amazon.com, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NVDA', 'NVIDIA Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TSLA', 'Tesla, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TM', 'Toyota Motor Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BP', 'BP p.l.c.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AZN', 'AstraZeneca PLC', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('UL', 'Unilever PLC', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TCS.NS', 'Tata Consultancy Services Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('INFY.NS', 'Infosys Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('HDFCBANK.NS', 'HDFC Bank Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('WIPRO.NS', 'Wipro Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('X:BTC-USD', 'Bitcoin USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:ETH-USD', 'Ethereum USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:SOL-USD', 'Solana USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:ADA-USD', 'Cardano USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:DOT-USD', 'Polkadot USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('A', 'Agilent Technologies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AA', 'Alcoa Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AACPW', 'Apogee Acquisition Corp', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('AAP', 'Advance Auto Parts, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AARD', 'Aardvark Therapeutics, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AARTY', 'Airtel Africa Plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AAXBF', 'AirAsia Group Berhad', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ABBV', 'AbbVie Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ABNB', 'Airbnb, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ABT', 'Abbott Laboratories', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ACDC', 'ProFrac Holding Corp.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ACGL', 'Arch Capital Group Ltd.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ACN', 'Accenture plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ACYQ', 'FT Vest Autocallable Barrier & High Income ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('ADANIPORTS.NS', 'Adani Ports and Special Economic Zone Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('ADBE', 'Adobe Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ADI', 'Analog Devices, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ADM', 'Archer-Daniels-Midland Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ADP', 'Automatic Data Processing, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ADSK', 'Autodesk, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ADTC', 'Advanced Deposition Technologies, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ADTTF', 'Advantest Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ADWYF', 'Adways Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AEE', 'Ameren Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AEP', 'American Electric Power Company, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AES', 'The AES Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AEUSF', 'Active Energy Group Plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AEUXF', 'Atomic Eagle Limited', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('AFGVY', 'Agfa-Gevaert NV', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AFL', 'Aflac Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AGG', 'iShares Core U.S. Aggregate Bond ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('AGH', 'AGH', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('AHOAS', 'Arrived Homes, LLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AHRFS', 'Arrived Homes 3, Llc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AHWVS', 'Arrived Homes, LLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AIG', 'American International Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AIMFF', 'Aimia Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AIO', 'Virtus Artificial Intelligence & Technology Opportunities Fund', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AIZ', 'Assurant, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AJG', 'Arthur J. Gallagher & Co.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AKAM', 'Akamai Technologies, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AKAN', 'Akanda Corp.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('ALB', 'Albemarle Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ALGN', 'Align Technology, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ALL', 'The Allstate Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ALLE', 'Allegion plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ALSAF', 'Alpha Star Acquisition Corporation', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('ALT', 'Altimmune, Inc.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('AM', 'Antero Midstream Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AMA', 'Defiance Daily Target 2X Long AMAT ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('AMAT', 'Applied Materials, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AMBFF', 'Ambu A/S', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AMCCF', 'Amcor plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AMCR', 'Amcor plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AMD', 'Advanced Micro Devices, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AME', 'AMETEK, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AMGN', 'Amgen Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AMIGF', 'Admiral Group plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AMIH', 'American International Holdings Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AMP', 'Ameriprise Financial, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AMT', 'American Tower Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AMX', 'América Móvil, S.A.B. de C.V.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ANET', 'Arista Networks, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ANT', 'Anthropic, PBC', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AOBI', 'American Oriental Bioengineering, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AON', 'Aon plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AOS', 'A. O. Smith Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AP', 'Ampco-Pittsburgh Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('APA', 'APA Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('APCB', 'ActivePassive Core Bond ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('APD', 'Air Products and Chemicals, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('APH', 'Amphenol Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('APHU', 'T-Rex 2x Long Aph Daily Target ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('APMCU', 'AmperCap Acquisition Company', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('APMNF', 'Northmark Metals Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('APMU', 'ActivePassive Intermediate Municipal Bond ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('APO', 'Apollo Global Management, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('APP', 'AppLovin Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('APTV', 'Aptiv PLC', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ARE', 'Alexandria Real Estate Equities, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ARES', 'Ares Management Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AROW', 'Arrow Financial Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ARR', 'ARMOUR Residential REIT, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ARVUS', 'Arrived Homes 3, Llc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ASB', 'Associated Banc-Corp', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ASIANPAINT.NS', 'Asian Paints Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('ASNS', 'Actelis Networks, Inc.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('ATGAF', 'AltaGas Ltd.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('ATO', 'Atmos Energy Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ATTOF', 'Atento S.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ATUSF', 'Altius Minerals Corporation', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('AUGO', 'Aura Minerals Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AURT', 'Attune RTD, Inc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AVB', 'AvalonBay Communities Inc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AVGO', 'Broadcom Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AVHNF', 'Ackermans & Van Haaren NV', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('AVY', 'Avery Dennison Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AWF', 'AllianceBernstein Global High Income Fund', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AWINW', 'AERWINS Technologies Inc.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('AWK', 'American Water Works Company, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AXISBANK.BO', 'Axis Bank Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('AXISBANK.NS', 'Axis Bank Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('AXON', 'Axon Enterprise, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AXP', 'American Express Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('AYA', 'Aya Gold & Silver Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('AZO', 'AutoZone, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('B', 'Barrick Mining Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BA', 'The Boeing Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BABA', 'Alibaba Group Holding Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BAC', 'Bank of America Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BACC', 'Blue Acquisition Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('BAJFINANCE.BO', 'Bajaj Finance Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('BAJFINANCE.NS', 'Bajaj Finance Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('BALL', 'Ball Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BAX', 'Baxter International Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BBY', 'Best Buy Co., Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BCEFF', 'BCE Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BCEXF', 'BCE Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BCO', 'The Brink''s Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BCYIF', 'iShares Public Limited Company - iShares Core FTSE 100 UCITS ETF', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BDX', 'Becton, Dickinson and Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BE', 'Bloom Energy Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BECEF', 'BCE Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BEN', 'Franklin Templeton Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BEPI', 'Brookfield BRP Holdings (Canada', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BF.B', 'Brown-Forman Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BFH', 'Bread Financial Holdings, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BFLR', 'BlueFlare, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('BG', 'Bunge Global SA', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BGB', 'Blackstone Strategic Credit 2027 Term Fund', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BGLC', 'BioNexus Gene Lab Corp.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('BH', 'Biglari Holdings Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BHARTIARTL.NS', 'Bharti Airtel Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('BHCCF', 'Benchmark Holdings plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BHDG', 'Nicholas Bitcoin Tail ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('BIIB', 'Biogen Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('BIMI', 'BIMI Holdings Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BIOYF', 'BioSyent Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BIT', 'BlackRock Multi-Sector Income Trust', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BKNG', 'Booking Holdings Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('BKR', 'Baker Hughes Company', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('BKZHY', 'Erste Bank Polska S.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BLDR', 'Builders FirstSource, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BLEVF', 'Beleave Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BLGFF', 'Baillie Gifford US Growth Trust PLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BLK', 'BlackRock, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BMRN', 'BioMarin Pharmaceutical Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('BMY', 'Bristol-Myers Squibb Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BND', 'Vanguard Total Bond Market Index Fund ETF Shares', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('BNHUF', 'Bonheur ASA', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BNY', 'The Bank of New York Mellon Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BOLD', 'Boundless Bio, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('BPH', 'BP p.l.c. ADRhedged', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('BR', 'Broadridge Financial Solutions, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BRAGF', 'BAUER Aktiengesellschaft', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BRAXF', 'Braxia Scientific Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BRCTF', 'BioArctic AB (publ)', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BRIOF', 'Magna Terra Minerals Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BRK-B', 'Berkshire Hathaway Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BRK.B', 'Berkshire Hathaway Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BRO', 'Brown & Brown, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BROGF', 'Brooge Energy Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BRRLY', 'Barry Callebaut AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BRTHY', 'Brother Industries, Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BRTMW', 'B&R Technology Merger Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('BSAA', 'BEST SPAC I Acquisition Corp.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('BSX', 'Boston Scientific Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BTC', 'Grayscale Bitcoin Mini Trust ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('BTC-USD', 'Bitcoin USD', 'CRYPTO', 'CCC', 'USD', TRUE),
    ('BTQ', 'BTQ Technologies Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('BTSBF', 'Betsson AB (publ)', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BUIL', 'Rebuild America ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('BUKS', 'Butler National Corporation', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('BVRXF', 'Bellavista Resources Limited', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('BWET', 'Breakwave Tanker Shipping ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('BX', 'Blackstone Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BXP', 'BXP, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('BZLFY', 'Bunzl plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('BZRD', 'Blubuzzard, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('C', 'Citigroup Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CAAP', 'Corporación América Airports S.A.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CAG', 'Conagra Brands, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CAH', 'Cardinal Health, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CAIB', 'California International Bank, N.A.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('CARR', 'Carrier Global Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CASY', 'Casey''s General Stores, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CAT', 'Caterpillar Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CATG', 'Leverage Shares 2X Long CAT Daily ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('CATL', 'Catalyst Acquisition Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('CB', 'Chubb Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CBBHF', 'Cobalt Blue Holdings Limited', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('CBLNF', 'Mersen S.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CBOE', 'Cboe Global Markets, Inc.', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('CBRE', 'CBRE Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CBRS', 'Cerebras Systems Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CBRZ', 'Tradr 2X Short CBRS Daily ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('CCI', 'Crown Castle Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CCL', 'Carnival Corporation Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CCOEF', 'Capcom Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CDNS', 'Cadence Design Systems, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CDW', 'CDW Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CEG', 'Constellation Energy Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CEJOF', 'Cresco Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CETX', 'Cemtrex, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('CF', 'CF Industries Holdings, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CFG', 'Citizens Financial Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CFIGF', 'Challenger Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CGGO', 'Capital Group Global Growth Equity ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('CGTX', 'Cognition Therapeutics, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('CHCI', 'Comstock Holding Companies, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('CHD', 'Church & Dwight Co., Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CHMN', 'Chester Mining Company', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CHRRF', 'Chorus Aviation Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CHRW', 'C.H. Robinson Worldwide, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CHTR', 'Charter Communications, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CI', 'The Cigna Group', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CIEN', 'Ciena Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CINF', 'Cincinnati Financial Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CL', 'Colgate-Palmolive Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CLPXF', 'China Longyuan Power Group Corporation Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CLS', 'Celestica Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CLVR', 'Clever Leaves Holdings Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CLX', 'The Clorox Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CLYAF', 'iShares Global Agriculture Index ETF', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CMCSA', 'Comcast Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CME', 'CME Group Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CMG', 'Chipotle Mexican Grill, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CMI', 'Cummins Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CMS', 'CMS Energy Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CNC', 'Centene Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CNO', 'CNO Financial Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CNP', 'CenterPoint Energy, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CNSMF', 'Mantle Minerals Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CNYA', 'iShares MSCI China A ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('COF', 'Capital One Financial Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('COHR', 'Coherent Corp.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('COIN', 'Coinbase Global, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('COO', 'The Cooper Companies, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('COP', 'ConocoPhillips', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('COPR', 'Idaho Copper Corporation', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('COR', 'Cencora, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('COST', 'Costco Wholesale Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('COWPP', 'Canal Capital Corporation PFD EXCH $1.30', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('COXGF', 'Cox Infrastructure Group, S.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CPADF', 'Cookpad Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CPAY', 'Corpay, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CPRT', 'Copart, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CPT', 'Camden Property Trust', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CRD.A', 'Crawford & Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CRF', 'Cornerstone Total Return Fund, Inc.', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('CRH', 'CRH plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CRL', 'Charles River Laboratories International, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CRM', 'Salesforce, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CRMLW', 'Critical Metals Corp.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('CRSQ', 'Corporate Restaurant Concepts, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CRWD', 'CrowdStrike Holdings, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CSCIF', 'COSCIENS Biopharma Inc.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('CSCL', 'Direxion Daily CSCO Bull 2X Shares', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('CSCO', 'Cisco Systems, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CSGP', 'CoStar Group, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CSRA', 'Cohen & Steers Real Assets Active ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('CSX', 'CSX Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CTAAU', 'ClearThink 1 Acquisition Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('CTAS', 'Cintas Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CTAZF', 'China Star Entertainment Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CTFTS', 'Cityfunds I, LLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CTOS', 'Custom Truck One Source, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CTSH', 'Cognizant Technology Solutions Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('CTUY', 'Century Next Financial Corporation', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('CTVA', 'Corteva, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CVNA', 'Carvana Co.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CVS', 'CVS Health Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CVX', 'Chevron Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('CWNOF', 'ChineseWorldNet.Com Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('CYCUW', 'Cycurion, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('D', 'Dominion Energy, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DAL', 'Delta Air Lines, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DASH', 'DoorDash, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('DD', 'DuPont de Nemours, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DDOG', 'Datadog, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('DE', 'Deere & Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DECK', 'Deckers Outdoor Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DEDVF', 'Decisive Dividend Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('DELL', 'Dell Technologies Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DEMO', 'Democrasoft Holdings, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('DFIN', 'Donnelley Financial Solutions, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DG', 'Dollar General Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DGX', 'Quest Diagnostics Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DHI', 'D.R. Horton, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DHR', 'Danaher Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DIA', 'State Street SPDR Dow Jones Industrial Average ETF Trust', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('DICCF', 'DIC Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('DIS', 'The Walt Disney Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DIT', 'AMCON Distributing Company', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('DIV', 'Global X SuperDividend U.S. ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('DJIA', 'Global X Dow 30 Covered Call ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('DLR', 'Digital Realty Trust, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DLTR', 'Dollar Tree, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('DNRGF', 'D3 Energy Limited', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('DOC', 'Healthpeak Properties, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DOT', 'DOT', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('DOV', 'Dover Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DOW', 'Dow Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DPZ', 'Domino''s Pizza, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('DQSE', 'FT Vest NASDAQ-100 Dual Directional Buffer ETF - September', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('DRI', 'Darden Restaurants, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DRMTY', 'Dr. Martens plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('DRUG', 'Bright Minds Biosciences Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('DSCSY', 'Disco Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('DTE', 'DTE Energy Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DUK', 'Duke Energy Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DVA', 'DaVita Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DVN', 'Devon Energy Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('DVVDF', 'Dividend Select 15 Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('DXCM', 'DexCom, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('EA', 'Electronic Arts Inc', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('EBAY', 'eBay Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ECCC', 'Eagle Point Credit Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ECHO', 'EchoStar Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ECL', 'Ecolab Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ED', 'Consolidated Edison, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EDGQ', 'Global X Nasdaq-100 Income Edge ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('EDVMF', 'Endeavour Mining plc', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('EEIQ', 'EpicQuest Education Group International Limited', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('EEM', 'iShares MSCI Emerging Markets ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('EEMX', 'State Street SPDR MSCI Emerging Markets Fossil Fuel Reserves Free ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('EFNCF', 'Legal & General UCITS ETF Plc - L&G Longer Dated All Commodities UCITS ETF', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('EFX', 'Equifax Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EG', 'Everest Group, Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EGOC', 'Energy 1 Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('EIX', 'Edison International', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EKZRF', 'Eckert & Ziegler SE', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('EL', 'The Estée Lauder Companies Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ELV', 'Elevance Health, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EMDM', 'First Trust Bloomberg Emerging Market Democracies ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('EME', 'EMCOR Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EMR', 'Emerson Electric Co.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ENHD', 'Energroup Holdings Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ENHE', 'iShares Enhanced Emerging Markets Active ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('ENSV', 'Enservco Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ENTEF', 'ESE Entertainment Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ENVB', 'Enveric Biosciences, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('EOG', 'EOG Resources, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EOT', 'Eaton Vance National Municipal Opportunities Trust', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EPTI', 'Environmental Packaging Technologies Holdings, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('EPV', 'ProShares UltraShort FTSE Europe', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('EQIX', 'Equinix, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('EQR', 'Equity Residential', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EQT', 'EQT Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EQTRF', 'Altamira Gold Corp.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('ERC', 'Allspring Multi-Sector Income Fund', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('ERIE', 'Erie Indemnity Company', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ES', 'Eversource Energy', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ESS', 'Essex Property Trust, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ETERNAL.BO', 'Eternal Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('ETERNAL.NS', 'Eternal Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('ETH', 'Grayscale Ethereum Mini Trust ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('ETN', 'Eaton Corporation plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ETR', 'Entergy Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EVCO', 'EVCO', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('EVRG', 'Evergy, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('EVRYF', 'Evolve Royalties Ltd', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('EVSO', 'Evolution Solar Corp', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('EVTWF', 'Vertical Aerospace Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('EVYM', 'Eaton Vance High Income Municipal ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('EW', 'Edwards Lifesciences Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EWV', 'ProShares UltraShort MSCI Japan', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('EWY', 'iShares MSCI South Korea ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('EXC', 'Exelon Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('EXE', 'Expand Energy Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('EXPD', 'Expeditors International of Washington, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EXPE', 'Expedia Group, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('EXR', 'Extra Space Storage Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('EXYNW', 'Exyn Technologies, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('F', 'Ford Motor Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FACT', 'FACT II Acquisition Corp', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('FANG', 'Diamondback Energy, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FAST', 'Fastenal Company', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FAX', 'Abrdn Asia-Pacific Income Fund Inc', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('FBX', 'Corgi META 2x Daily ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('FCELB', 'FuelCell Energy, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('FCX', 'Freeport-McMoRan Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FDS', 'FactSet Research Systems Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FDX', 'FedEx Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FDXF', 'FedEx Freight Holding Company, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FE', 'FirstEnergy Corp.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FEMB', 'First Trust Emerging Markets Local Currency Bond ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('FENI', 'Fidelity Enhanced International ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('FERAR', 'Fifth Era Acquisition Corp I', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('FFIV', 'F5, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FICO', 'Fair Isaac Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FINN', 'First National of Nebraska, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('FIS', 'Fidelity National Information Services, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FISV', 'Fiserv, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FITB', 'Fifth Third Bancorp', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FIX', 'Comfort Systems USA, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FJTNF', 'Fuji Media Holdings, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('FLEX', 'Flex Ltd.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FLG', 'Flagstar Bank, National Association', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FLMP', 'Flame Seal Products, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('FLRG', 'Fidelity U.S. Multifactor ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('FLUD', 'Franklin Ultra Short Bond ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('FMCCN', 'Federal Home Loan Mortgage Corporation', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('FMHI', 'First Trust Municipal High Income ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('FNKO', 'Funko, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FOFO', 'Hang Feng Technology Innovation Co., Ltd.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('FOX', 'Fox Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FOXA', 'Fox Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FPRUY', 'Fraport AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('FRD', 'Friedman Industries, Incorporated', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FRT', 'Federal Realty Investment Trust', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FSCO', 'FS Credit Opportunities Corp.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FSLR', 'First Solar, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FTAI', 'FTAI Aviation Ltd.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FTNT', 'Fortinet, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('FTV', 'Fortive Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FUN', 'Six Flags Entertainment Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FUTU', 'Futu Holdings Limited', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('FVRR', 'Fiverr International Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FX', 'FX', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('FX:AUDUSD', 'AUD/USD', 'FX', 'FX', 'USD', TRUE),
    ('FX:CADUSD', 'CAD/USD', 'FX', 'FX', 'USD', TRUE),
    ('FX:CHFUSD', 'CHF/USD', 'FX', 'FX', 'USD', TRUE),
    ('FX:EURUSD', 'EUR/USD', 'FX', 'FX', 'USD', TRUE),
    ('FX:GBPUSD', 'GBP/USD', 'FX', 'FX', 'USD', TRUE),
    ('FX:JPYUSD', 'JPY/USD', 'FX', 'FX', 'USD', TRUE),
    ('FX:NZDUSD', 'NZD/USD', 'FX', 'FX', 'USD', TRUE),
    ('FX:USDCAD', 'USD/CAD', 'FX', 'FX', 'CAD', TRUE),
    ('FX:USDINR', 'USD/INR', 'FX', 'FX', 'INR', TRUE),
    ('FXY', 'Invesco CurrencyShares Japanese Yen Trust', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('GAIA', 'Gaia, Inc.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('GAPJ', 'Golden Apple Oil & Gas Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GD', 'General Dynamics Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GDDY', 'GoDaddy Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GDTC', 'CytoMed Therapeutics Limited', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('GE', 'GE Aerospace', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GEHC', 'GE HealthCare Technologies Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('GEN', 'Gen Digital Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('GERS', 'CleanTech Alpha Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GEV', 'GE Vernova Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GFTRF', 'Gold''n Futures Mineral Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GILD', 'Gilead Sciences, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('GIPIF', 'Green Impact Partners Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GIS', 'General Mills, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GL', 'Globe Life Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GLD', 'SPDR Gold Shares', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('GLDN', 'Nicholas Gold Income ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('GLOBX', 'BrandywineGLOBAL Global Opp Bd USDH IS', 'EQUITY_US', 'NASDAQ', 'USD', TRUE),
    ('GLW', 'Corning Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GLWG', 'Leverage Shares 2X Long GLW Daily ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('GM', 'General Motors Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GMALY', 'Genting Malaysia Berhad', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('GMTH', 'GMTech Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GMVDF', 'G Medical Innovations Holdings Ltd', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GNPX', 'Genprex, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('GNRC', 'Generac Holdings Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GOOG', 'Alphabet Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('GPC', 'Genuine Parts Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GPN', 'Global Payments Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GRDOS', 'Arrived Homes 5, LLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GRMN', 'Garmin Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GS', 'The Goldman Sachs Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('GSRF', 'GSR IV Acquisition Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('GTBP', 'GT Biopharma, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('GTPS', 'Great American Bancorp, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('GURE', 'Gulf Resources, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('GURNF', 'Gurunavi, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('GWW', 'W.W. Grainger, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HAL', 'Halliburton Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HAS', 'Hasbro, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HBAN', 'Huntington Bancshares Incorporated', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HBNC', 'Horizon Bancorp, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HCA', 'HCA Healthcare, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HCGI', 'Huntwicke Capital Group Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('HD', 'The Home Depot, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HDFCBANK.BO', 'HDFC Bank Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('HDRNW', 'Hadron Energy, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('HDVXF', 'Herald Investment Trust PLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HELX', 'Franklin Genomic Advancements ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('HEQQ', 'JPMorgan Nasdaq Hedged Equity Laddered Overlay ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('HIG', 'The Hartford Insurance Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HII', 'Huntington Ingalls Industries, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HINDUNILVR.NS', 'Hindustan Unilever Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('HJUN', 'Corgi U.S. Equities 100% Structured Buffer ETF - June Series', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('HLDCY', 'Henderson Land Development Company Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HLNE', 'Hamilton Lane Incorporated', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HLT', 'Hilton Worldwide Holdings Inc. Common Stock', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HNHCF', 'Honeys Holdings Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HON', 'Honeywell International Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HONA', 'Honeywell Aerospace Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HOOD', 'Robinhood Markets, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HPE', 'Hewlett Packard Enterprise Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HPHTF', 'Hamamatsu Photonics K.K.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HPHTY', 'Hamamatsu Photonics K.K.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HPQ', 'HP Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HRL', 'Hormel Foods Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HSBH', 'HSBC Holdings PLC ADRhedged', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('HSFI', 'Homeland Safety International, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HSHZY', 'Hoshizaki Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HSIC', 'Henry Schein, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HST', 'Host Hotels & Resorts, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('HSTA', 'Hestia Insight Inc.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('HSY', 'The Hershey Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HTT', 'High Templar Tech Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HUBB', 'Hubbell Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HUM', 'Humana Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HUPHY', 'Hutchison Port Holdings Trust', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HWARF', 'Heiwa Real Estate Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HWM', 'Howmet Aerospace Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('HXA', 'Mast HedgeIndex Corporate Arbitrage ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('HXPN', 'Harris Exploration, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('HYAC', 'Haymaker Acquisition Corp V', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IAUGF', 'Insurance Australia Group Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IB', 'IB', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('IBDZ', 'iShares iBonds Dec 2034 Term Corporate ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('IBKR', 'Interactive Brokers Group, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('IBM', 'International Business Machines Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IBSS', 'Integrated Business Systems & Services, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ICABY', 'CTF Media & Entertainment Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ICE', 'Intercontinental Exchange, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ICICIBANK.BO', 'ICICI Bank Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('ICICIBANK.NS', 'ICICI Bank Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('IDCC', 'InterDigital, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('IDPUF', 'IDP Education Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IDVY', 'First Trust International Rising Dividend Achievers ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('IDXX', 'IDEXX Laboratories, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('IE', 'Ivanhoe Electric Inc.', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('IEX', 'IDEX Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IFF', 'International Flavors & Fragrances Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IFLN', 'Invesco Bloomberg Enhanced Fallen Angels ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('IFV', 'First Trust Dorsey Wright International Focus 5 ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('IFXY', 'Infrax Systems, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('IGNE', 'Igene Biotechnology, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IHS', 'IHS Holding Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IJK', 'iShares S&P Mid-Cap 400 Growth ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('IMPJY', 'Webuild S.p.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IN', 'IN', 'EQUITY_US', 'YHD', 'USD', TRUE),
    ('INCY', 'Incyte Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('INFY', 'Infosys Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('INFY.BO', 'Infosys Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('INT', 'Corgi Intc 2x Daily ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('INTA', 'Intapp, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('INTC', 'Intel Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('INTL', 'Main International ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('INTU', 'Intuit Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('INVH', 'Invitation Homes Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IP', 'International Paper Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IPGLF', 'Interpump Group S.p.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IPGYY', 'Interpump Group S.p.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IQV', 'IQVIA Holdings Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IR', 'Ingersoll Rand Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IREMF', 'iShares Public Limited Company - iShares MSCI EM UCITS ETF USD (Dist)', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IRM', 'Iron Mountain Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IRSIF', 'iShares IV Public Limited Company - iShares Fallen Angels High Yield Corporate Bond UCITS ETF', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ISHXF', 'iShares Canadian Government Bond Index ETF', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ISNRU', 'Snow Rothschild Acquisition Corp', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('ISRG', 'Intuitive Surgical, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ISRJF', 'ReGen III Corp.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('ISWN', 'Amplify BlackSwan ISWN ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('IT', 'Gartner, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ITC.BO', 'ITC Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('ITC.NS', 'ITC Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('ITDH', 'Ishares Lifepath Target Date 2060 ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('ITEX', 'ITEX Corporation', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('ITHAW', 'ITHAX Acquisition Corp III', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('ITMIF', 'iTech Minerals Ltd', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ITW', 'Illinois Tool Works Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IVCBF', 'Invest Acquisition Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IVGAF', 'IVGAF', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IVIXF', 'Invion Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IVPEF', 'ISHARES V PLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('IVZ', 'Invesco Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('IWM', 'iShares Russell 2000 ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('J', 'Jacobs Solutions Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('JADE', 'JPMorgan Active Developing Markets Equity ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('JBHT', 'J.B. Hunt Transport Services, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('JBK', 'Corporate Backed Trust Certificates, Goldman Sachs Capital I Securities-Backed Series 2004-6 04-6 A1 3.50', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('JBL', 'Jabil Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('JCI', 'Johnson Controls International plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('JDST', 'Direxion Daily Junior Gold Miners Index Bear 2X Shares', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('JEM', '707 Cayman Holdings Limited', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('JEPI', 'JPMorgan Equity Premium Income ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('JKHY', 'Jack Henry & Associates, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('JNHMF', 'Jack Nathan Medical Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('JNJ', 'Johnson & Johnson', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('JOBX', 'Tradr 2X Long JOBY Daily ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('JPM', 'JPMorgan Chase & Co.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('JPPIF', 'Japan Post Insurance Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('JUKCF', 'Juki Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('KAEPY', 'The Kansai Electric Power Company, Incorporated', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('KDP', 'Keurig Dr Pepper Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('KEY', 'KeyCorp', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KEYS', 'Keysight Technologies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KHC', 'The Kraft Heinz Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KIM', 'Kimco Realty Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KKR', 'KKR & Co. Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KLAC', 'KLA Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('KMB', 'Kimberly-Clark Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('KMI', 'Kinder Morgan, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KO', 'The Coca-Cola Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KOLR', 'Kolorfusion International, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('KOTAKBANK.BO', 'Kotak Mahindra Bank Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('KOTAKBANK.NS', 'Kotak Mahindra Bank Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('KPLUY', 'K+S Aktiengesellschaft', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('KR', 'The Kroger Co.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('KVUE', 'Kenvue Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('L', 'Loews Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LDOS', 'Leidos Holdings, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LDRI', 'iShares iBonds 1-5 Year TIPS Ladder ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('LEN', 'Lennar Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LFAC', 'Leapfrog Acquisition Corporation', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('LGHL', 'Lion Group Holding Ltd.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('LGPS', 'LogProstyle Inc.', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('LH', 'Labcorp Holdings Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LHX', 'L3Harris Technologies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LIBD', 'LifeX 2065 Inflation-Protected Longevity Income ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('LICI.NS', 'Life Insurance Corporation of India', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('LII', 'Lennox International Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LIN', 'Linde plc', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('LINRF', 'Liontown Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('LITE', 'Lumentum Holdings Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('LITZ', 'Tradr 2X Short LITE Daily ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('LLKKF', 'Lake Resources NL', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('LLY', 'Eli Lilly and Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LMT', 'Lockheed Martin Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LNMG', 'Linike Medical Group Ltd.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('LNT', 'Alliant Energy Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('LOBEF', 'Lobe Sciences Ltd.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('LOMEF', 'Black Spruce Exploration Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('LONA', 'LeonaBio, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('LOTI', 'Liberty One Tactical Income ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('LOW', 'Lowe''s Companies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LRCX', 'Lam Research Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('LSAF', 'LeaderSharesTM AlphaFactor US Core Equity ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('LSEQ', 'Harbor Long-Short Equity ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('LT.BO', 'Larsen & Toubro Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('LT.NS', 'Larsen & Toubro Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('LULU', 'lululemon athletica inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('LUV', 'Southwest Airlines Co.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LVS', 'Las Vegas Sands Corp.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LYB', 'LyondellBasell Industries N.V.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('LYTS', 'LSI Industries Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('LYV', 'Live Nation Entertainment, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('M', 'Macy''s, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MA', 'Mastercard Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MAA', 'Mid-America Apartment Communities, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MAR', 'Marriott International, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MARUTI.BO', 'Maruti Suzuki India Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('MARUTI.NS', 'Maruti Suzuki India Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('MAS', 'Masco Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MBUMY', 'Mabuchi Motor Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MCD', 'McDonald''s Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MCHP', 'Microchip Technology Incorporated', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MCHVF', 'MGM China Holdings Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MCK', 'McKesson Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MCO', 'Moody''s Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MDAW', 'Media Way Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MDLZ', 'Mondelez International, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MDRA', 'Medra Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MDSQF', 'Minsud Resources Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MDT', 'Medtronic plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MEC', 'Mayville Engineering Company, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MET', 'MetLife, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('META', 'Meta Platforms, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('META.BO', 'String Metaverse Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('MFM', 'Aberdeen Municipal Income Fund', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MGA', 'Magna International Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MGM', 'MGM Resorts International', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MITFY', 'Mitie Group plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MKC', 'McCormick & Company, Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MKSEF', 'Marksmen Energy Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MLM', 'Martin Marietta Materials, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MLYCF', 'Multi-Metal Development Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MMM', '3M Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MMSDF', 'Macarthur Minerals Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MNESP', 'MSA Safety Incorporated', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MNSAF', 'Mineros S.A.', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('MNST', 'Monster Beverage Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MO', 'Altria Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MOGMF', 'Mogotes Metals Inc.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('MOHCY', 'Motor Oil (Hellas) Corinth Refineries S.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MOS', 'The Mosaic Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MPAA', 'Motorcar Parts of America, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MPC', 'Marathon Petroleum Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MPEVF', 'M.P. Evans Group PLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MPWR', 'Monolithic Power Systems, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MRCO', 'Mercator Acquisition Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('MRK', 'Merck & Co., Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MRKR', 'Marker Therapeutics, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('MRNA', 'Moderna, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MRP', 'Millrose Properties, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MRSH', 'Marsh & McLennan Companies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MRT', 'Marti Technologies, Inc.', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('MRVL', 'Marvell Technology, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MS', 'Morgan Stanley', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MSCI', 'MSCI Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MSI', 'Motorola Solutions, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MTASF', 'Montana Aerospace AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MTB', 'M&T Bank Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MTD', 'Mettler-Toledo International Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('MTHRF', 'M3, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MTWIS', 'MTWIS', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MTWMS', 'Masterworks Vault 3, Llc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MU', 'Micron Technology, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('MUNG', 'Northern Trust 2046 Tax-Exempt Distributing Ladder ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('MWKHS', 'Masterworks 287, Llc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MWTES', 'Masterworks 289, LLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('MYBUF', 'Meyer Burger Technology AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NAPD', 'NAPC Defense, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('NBIG', 'Leverage Shares 2X Long NBIS Daily ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('NBKCF', 'National Bank of Canada', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NC', 'NACCO Industries, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NCI', 'Neo-Concept International Group Holdings Limited', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('NCLH', 'Norwegian Cruise Line Holdings Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NDAQ', 'Nasdaq, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NDSN', 'Nordson Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NEE', 'NextEra Energy, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NEM', 'Newmont Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NFEGP', 'New Fortress Energy Inc. Series A Mandatorily Convertible Preferred Stock', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NFLX', 'Netflix, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NFTM', 'The NFT Marketplace, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('NGCG', 'New Generation Consumer Group, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('NGG', 'National Grid plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NGKSY', 'Niterra Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NI', 'NiSource Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NIV', 'NIV', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('NKE', 'NIKE, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NMNZF', 'Nortec Minerals Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NMREF', 'Namibia Critical Metals Inc.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('NMRK', 'Newmark Group, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NNMTF', 'Nine Entertainment Co. Holdings Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NOC', 'Northrop Grumman Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NOW', 'ServiceNow, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NPB', 'Northpointe Bancshares, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NRG', 'NRG Energy, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NSANF', 'Nissan Motor Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NSC', 'Norfolk Southern Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NSGP', 'NewStream Energy Technologies Group, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NSMG', 'National Storm Management, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NTAP', 'NetApp, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NTPC.NS', 'NTPC Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('NTRS', 'Northern Trust Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NUE', 'Nucor Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NUSC', 'Nuveen ESG Small-Cap ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('NV', 'NV', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NVD', 'Graniteshares 2x Short NVDA Daily ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('NVOS', 'Novo Integrated Sciences, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NVPLF', 'Nevaro Capital Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NVR', 'NVR, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NWS', 'News Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NWSA', 'News Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('NXFTY', 'Next 15 Group plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('NXP', 'Nuveen Select Tax-Free Income Portfolio', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('NXPI', 'NXP Semiconductors N.V.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('O', 'Realty Income Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ODFL', 'Old Dominion Freight Line, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('OHM', 'OHM', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('OKE', 'ONEOK, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('OLN', 'Olin Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('OM', 'Outset Medical, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('OMC', 'Omnicom Group Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('OMH', 'Ohmyhome Limited', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('ON', 'ON Semiconductor Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('OPPJ', 'WisdomTree Japan Opportunities Fund', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('ORCL', 'Oracle Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ORLY', 'O''Reilly Automotive, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('OSW', 'OneSpaWorld Holdings Limited', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('OTIS', 'Otis Worldwide Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('OXY', 'Occidental Petroleum Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('P', 'Everpure, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PABD', 'iShares Paris-Aligned Climate Optimized MSCI World ex USA ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('PALOW', 'Paloma Acquisition Corp I', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('PANG', 'Leverage Shares 2X Long PANW Daily ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('PANW', 'Palo Alto Networks, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PAR', 'PAR Technology Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PARR', 'Par Pacific Holdings, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PAYX', 'Paychex, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PBI', 'Pitney Bowes Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PBJN', 'PGIM S&P 500 Buffer 20 ETF - June', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('PCAR', 'PACCAR Inc', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PCG', 'PG&E Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PCLI', 'Protocall Technologies Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('PCRDF', 'PCA Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PCS', 'PGIM Corporate Bond 0-5 Year ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('PCSA', 'Processa Pharmaceuticals, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('PCSG', 'Polen 5Perspectives Small-Mid Growth ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('PCST', 'Pure Capital Solutions Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PCVX', 'Vaxcyte, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PDS', 'Precision Drilling Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PEG', 'Public Service Enterprise Group Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PEGRY', 'Pennon Group Plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PELAF', 'Pelican AI Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PENN', 'PENN Entertainment, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PEP', 'PepsiCo, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PFE', 'Pfizer Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PFG', 'Principal Financial Group, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PG', 'The Procter & Gamble Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PGR', 'The Progressive Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PH', 'Parker-Hannifin Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PHM', 'PulteGroup, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PHNMF', 'Phenom Resources Corp.', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('PIFMY', 'PT Indofood Sukses Makmur Tbk', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PITPF', 'PT Indocement Tunggal Prakarsa Tbk', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PJAN', 'Innovator U.S. Equity Power Buffer ETF - January', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('PKG', 'Packaging Corporation of America', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PKRKY', 'PT Krakatau Steel (Persero) Tbk', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PLD', 'Prologis, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PLFF', 'Orpheum Property, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PLLMF', 'Edge Copper Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PLTR', 'Palantir Technologies Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PM', 'Philip Morris International Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PMAP', 'PGIM S&P 500 Max Buffer ETF - April', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('PMDKF', 'PT. Mitra Adiperkasa Tbk', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PMMBF', 'Pembina Pipeline Corporation CUM PFD SER A 21', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PNC', 'The PNC Financial Services Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PNMXO', 'Public Service Company of New Mexico PFD 4.58%', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PNR', 'Pentair plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PNW', 'Pinnacle West Capital Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PO', 'PO', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('POAS', 'Phaos Technology Holdings (Caym', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('PODD', 'Insulet Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('POSAF', 'POSaBIT Systems Corporation', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('POSC', 'Positron Corporation', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('PPG', 'PPG Industries, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PPL', 'PPL Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PROSY', 'Prosus N.V.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PRU', 'Prudential Financial, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PRXRF', 'Purpose Investments Inc - Purpose XRP ETF', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PSA', 'Public Storage', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PSIL', 'AdvisorShares Psychedelics ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('PSKY', 'Paramount Skydance Corp', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PSX', 'Phillips 66', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PTAC', 'Patriot Acquisition Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('PTC', 'PTC Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('PUKPF', 'Prudential plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('PWR', 'Quanta Services, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('PYPL', 'PayPal Holdings, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('Q', 'Qnity Electronics, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('QBTS', 'D-Wave Quantum Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('QCOM', 'QUALCOMM Incorporated', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('QFF', 'Qualivian Focus Fund ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('QFLR', 'Innovator Nasdaq-100 Managed Floor ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('QGEN', 'Qiagen N.V.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('QNXC', 'QENEX Communications, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('QQDN', 'ProShares UltraShort QQQ Mega', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('QQQ', 'Invesco QQQ Trust', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('QQQI', 'NEOS NASDAQ-100(R) High Income ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('QWTR', 'Quest Water Global, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('QXL', 'Quantum X Labs Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('RADLF', 'Radial Research Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RAFE', 'PIMCO RAFI ESG U.S. ETF PIMCO RAFI ESG U.S. ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('RBCL', 'RBC Life Sciences, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RCL', 'Royal Caribbean Cruises Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RCVHS', 'RSE Archive, LLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('REBN', 'Reborn Coffee, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('REEEF', 'RareX Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('REG', 'Regency Centers Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('REGN', 'Regeneron Pharmaceuticals, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('RELIANCE.BO', 'Reliance Industries Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('REMG', 'Russell Investments Emerging Markets Equity ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('RF', 'Regions Financial Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RFAM', 'RF Acquisition Corp III', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('RGNLF', 'Regional S.A.B. de C.V.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RGR', 'Sturm, Ruger & Company, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RITPF', 'RIT Capital Partners Plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RIVX', 'Rivex Technology Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RJF', 'Raymond James Financial, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RKTO', 'Rocket One Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('RL', 'Ralph Lauren Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RMD', 'ResMed Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RMVEY', 'Rightmove plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RMYHY', 'Ramsay Health Care Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RNGG', 'Reno Gold Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ROCLF', 'Royal Olympic Cruise Lines, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ROK', 'Rockwell Automation, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ROL', 'Rollins, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ROP', 'Roper Technologies, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ROST', 'Ross Stores, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('RPGLF', 'Regent Pacific Group Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RQI', 'Cohen & Steers Quality Income Realty Fund, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RSCF', 'Reflect Scientific, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('RSEAS', 'RSE Archive, LLC - Membership Interests Series - 00Brady 2000 Tom Brady Rookie Card Fund', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('RSG', 'Republic Services, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RSPF', 'Invesco S&P 500 Equal Weight Financials ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('RTHCS', 'RSE COLLECTION LLC - MEMBERSHIP INT SER #105.ETH', 'EQUITY_US', 'OTC MARKETS GREY', 'USD', TRUE),
    ('RTX', 'RTX Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RVTY', 'Revvity, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('RYM', 'RYTHM, Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('RYPPF', 'RYU Apparel Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('S', 'SentinelOne, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SAUHF', 'Straumann Holding AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SBAC', 'SBA Communications Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SBIN.BO', 'State Bank of India', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('SBIN.NS', 'State Bank of India', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('SBSW', 'Sibanye Stillwater Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SBUX', 'Starbucks Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SCHC', 'Schwab International Small-Cap Equity ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SCHD', 'Schwab U.S. Dividend Equity ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SCHH', 'Schwab U.S. REIT ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SCHW', 'The Charles Schwab Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SCQCU', 'SPACCircle Acquisition Corp.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('SCSB', 'Sterling Capital Short Duration Bond ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('SDEM', 'Global X MSCI SuperDividend Emerging Markets ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SDTHF', 'Sdiptech AB (publ)', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SEELQ', 'Seelos Therapeutics, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SEOAY', 'Stora Enso Oyj', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('SEOFF', 'Stora Enso Oyj', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('SESPF', 'SeSa S.p.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SGRW', 'Harbor Active Small Cap Growth ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SHGR', 'Success Holding Group Corp. USA', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SHNDY', 'Schindler Holding AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SHOP', 'Shopify Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SHW', 'The Sherwin-Williams Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SHWDY', 'Resonac Holdings Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SIND', 'Sinda Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SIRZF', 'SIR Royalty Income Fund', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SJM', 'The J. M. Smucker Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SKBNF', 'Shikun & Binui Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SKLUY', 'Skellerup Holdings Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SKM', 'SK Telecom Co., Ltd.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SLB', 'SLB N.V.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SLNLF', 'Stella International Holdings Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SLV', 'iShares Silver Trust', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SMCI', 'Super Micro Computer, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SMDRF', 'Sierra Madre Gold and Silver Ltd.', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('SMTGF', 'SMA Solar Technology AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SNA', 'Snap-on Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SNAX', 'Stryve Foods, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SNDK', 'Sandisk Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SNPS', 'Synopsys, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SNPW', 'Sun Pacific Holding Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SO', 'The Southern Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SOFI', 'SoFi Technologies, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SOL', 'SOL', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SOLV', 'Solventum Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SOMC', 'Southern Michigan Bancorp, Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('SPARF', 'Spark Energy Minerals Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SPG', 'Simon Property Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SPGI', 'S&P Global Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SPL', 'Starpharma Pooled Development', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SPOT', 'Spotify Technology S.A.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SPXV', 'ProShares S&P 500 ex-Health Care ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SPY', 'State Street SPDR S&P 500 ETF Trust', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SRCRF', 'Scorpio Gold Corporation', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('SRE', 'Sempra', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SRHR', 'SRH REIT Covered Call ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('SRSG', 'Spirits Time International, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SRV', 'NXG Cushing Midstream Energy Fund', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('STBFF', 'Suntory Beverage & Food Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('STC', 'Stewart Information Services Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('STE', 'STERIS plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('STKCF', 'Strike Group Co., Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('STLD', 'Steel Dynamics, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('STT', 'State Street Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('STX', 'Seagate Technology Holdings plc', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('STZ', 'Constellation Brands, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SUIAF', 'Substrate Artificial Inteligence, S.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SUNPHARMA.NS', 'Sun Pharmaceutical Industries Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('SVCBF', 'Svenska Cellulosa Aktiebolaget SCA (publ)', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SVUHF', 'SRIVARU Holding Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SW', 'Smurfit Westrock Plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SWK', 'Stanley Black & Decker, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SWKS', 'Skyworks Solutions, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('SWPFF', 'Swire Properties Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SWRL', 'U-Swirl, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('SYF', 'Synchrony Financial', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SYK', 'Stryker Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SYY', 'Sysco Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('SZZLR', 'Sizzle Acquisition Corp. II', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('T', 'AT&T Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TAP', 'Molson Coors Beverage Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TATASTEEL.BO', 'Tata Steel Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('TBBA', 'TEB Bancorp, Inc', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('TCEFF', 'Terra Clean Energy Corp.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('TCRI', 'TechCom, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TCS.BO', 'Tata Consultancy Services Limited', 'EQUITY_IN', 'BSE', 'INR', TRUE),
    ('TCVNF', 'Tocvan Ventures Corp.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('TDG', 'TransDigm Group Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TDY', 'Teledyne Technologies Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TECH', 'Bio-Techne Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TECK', 'Teck Resources Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TEL', 'TE Connectivity plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TER', 'Teradyne, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TEXG', 'Terax Energy, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TFC', 'Truist Financial Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TFI', 'State Street SPDR Nuveen ICE Municipal Bond ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('TGLS', 'Tecnoglass Holdings Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TGNOF', 'Trigano S.A.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TGSHF', 'Mercanto Holdings Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TGT', 'Target Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('THCH', 'TH International Limited', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('THEPF', 'Thermador Groupe SA', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TIIV', 'AAM Todd International Intrinsic Value ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('TITAN.NS', 'Titan Company Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('TJX', 'The TJX Companies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TKHIF', 'Takara Holdings Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TKO', 'TKO Group Holdings, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TKYVY', 'Türkiye Vakiflar Bankasi Türk Anonim Ortakligi', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TLPC', 'Telpac Industries, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TLT', 'iShares 20+ Year Treasury Bond ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('TLTX', 'Global X Treasury Bond Enhanced Income ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('TMFC', 'Motley Fool 100 Index ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('TMO', 'Thermo Fisher Scientific Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TMSNY', 'Temenos AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TMUS', 'T-Mobile US, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TNGNQ', 'Tengion, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TNYZF', 'Tiny Ltd.', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('TOSCF', 'Tosoh Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TPET', 'Trio Petroleum Corp.', 'EQUITY_US', 'NYSE AMERICAN', 'USD', TRUE),
    ('TPL', 'Texas Pacific Land Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TPR', 'Tapestry, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TRCK', 'Track Group, Inc.', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('TRGP', 'Targa Resources Corp.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TRLM', 'Truleum, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TRMB', 'Trimble Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TROW', 'T. Rowe Price Group, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TRV', 'The Travelers Companies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TS', 'Tenaris S.A.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TSCO', 'Tractor Supply Company', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TSHA', 'Taysha Gene Therapies, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TSM', 'Taiwan Semiconductor Manufacturing Company Limited', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TSN', 'Tyson Foods, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TSNDF', 'TerrAscend Corp.', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('TSPG', 'TGI Solar Power Group Inc.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('TSUKY', 'Toyo Suisan Kaisha, Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TT', 'Trane Technologies plc', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TTD', 'The Trade Desk, Inc.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('TTUUF', 'Tokyu Fudosan Holdings Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TTW', 'TTW', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TTWO', 'Take-Two Interactive Software, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TXN', 'Texas Instruments Incorporated', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('TXT', 'Textron Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TYD', 'Direxion Daily 7-10 Year Treasury Bull 3X Shares', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('TYEKF', 'thyssenkrupp AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TYL', 'Tyler Technologies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('TYPMF', 'Tyro Payments Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('TZPC', 'ThermaFreeze Products Corporation', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('UAL', 'United Airlines Holdings, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('UBER', 'Uber Technologies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('UDR', 'UDR, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('UHS', 'Universal Health Services, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ULTA', 'Ulta Beauty, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ULTRACEMCO.NS', 'UltraTech Cement Limited', 'EQUITY_IN', 'NSE', 'INR', TRUE),
    ('UNDR', 'UnderSea Recovery Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('UNH', 'UnitedHealth Group Incorporated', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('UNP', 'Union Pacific Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('UPS', 'United Parcel Service, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('URI', 'United Rentals, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('USB', 'U.S. Bancorp', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('USLV', 'Direxion Daily Silver Bull 2X ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('UTWO', 'F/m US Treasury 2 Year Note ETF', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('UZX', 'Linkage Global Inc', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('V', 'Visa Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VACBF', 'Nykode Therapeutics AS', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VCV', 'Invesco California Value Municipal Income Trust', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VEEV', 'Veeva Systems Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VEMLF', 'Venture Corporation Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VEMY', 'Virtus Stone Harbor Emerging Markets High Yield Bond ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('VETZ', 'Academy Veteran Bond ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('VFMV', 'Vanguard U.S. Minimum Volatility ETF ETF Shares', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('VGFAF', 'VANECK UCITS ETFS PLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VICI', 'VICI Properties Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VIDI', 'Vident International Equity Strategy ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('VIV', 'Telefônica Brasil S.A.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VLNT', 'Vallant Financial, Inc.', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('VLO', 'Valero Energy Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VLTO', 'Veralto Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VMAX', 'Hartford US Value ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('VMC', 'Vulcan Materials Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VNRFY', 'Vienna Insurance Group AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VNTRF', 'Venator Materials PLC', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VO', 'Vanguard Morningstar Mid-Cap ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('VOD', 'Vodafone Group Public Limited Company', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('VOLVF', 'AB Volvo (publ)', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VOO', 'Vanguard S&P 500 ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('VOSSY', 'Vossloh AG', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VRRM', 'Verra Mobility Corporation', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('VRSK', 'Verisk Analytics, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('VRSN', 'VeriSign, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('VRT', 'Vertiv Holdings Co', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VRTX', 'Vertex Pharmaceuticals Incorporated', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('VRVR', 'Virtual Interactive Technologies Corp.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VST', 'Vistra Corp.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VTEPF', 'Videndum Plc', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VTI', 'Vanguard Morningstar Total Stock Market ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('VTR', 'Ventas, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VTRS', 'Viatris Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('VTYMF', 'Victory Metals Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('VYX', 'NCR Voyix Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VZ', 'Verizon Communications Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('VZTCF', 'Vaultz Capital Plc', 'EQUITY_US', 'OTC MARKETS OTCQB', 'USD', TRUE),
    ('WAB', 'Westinghouse Air Brake Technologies Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WAT', 'Waters Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WBD', 'Warner Bros. Discovery Inc', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('WBRE', 'Wild Brush Energy, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('WCUI', 'Wellness Center USA, Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('WDAY', 'Workday, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('WDC', 'Western Digital Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('WEC', 'WEC Energy Group, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WELL', 'Welltower Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WEXPF', 'Western Exploration Inc.', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('WFC', 'Wells Fargo & Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WGO', 'Winnebago Industries, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WM', 'Waste Management, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WMB', 'The Williams Companies, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WMK', 'Weis Markets, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WMT', 'Walmart Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('WPNTF', 'Warpaint London PLC', 'EQUITY_US', 'OTC MARKETS OTCQX', 'USD', TRUE),
    ('WRB', 'W. R. Berkley Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WRTBF', 'Wärtsilä Oyj Abp', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('WSM', 'Williams-Sonoma, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WSPCF', 'W-SCOPE Corporation', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('WST', 'West Pharmaceutical Services, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WTW', 'Willis Towers Watson Public Limited Company', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('WW', 'WW International, Inc.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('WXIBF', 'WuXi Biologics (Cayman) Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('WY', 'Weyerhaeuser Company', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('WYNN', 'Wynn Resorts, Limited', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('X:AVAX-USD', 'Avalanche USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:BCH-USD', 'Bitcoin Cash USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:BNB-USD', 'BNB USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:BTC-EUR', 'Bitcoin EUR', 'CRYPTO', 'CRYPTO', 'EUR', TRUE),
    ('X:BTC-INR', 'Bitcoin INR', 'CRYPTO', 'CRYPTO', 'INR', TRUE),
    ('X:DOGE-USD', 'Dogecoin USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:LINK-USD', 'Chainlink USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:LTC-USD', 'Litecoin USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('X:XRP-USD', 'XRP USD', 'CRYPTO', 'CRYPTO', 'USD', TRUE),
    ('XBOX', 'Roundhill Box Spread ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('XCOM', 'Corgi All Commodities 2x Daily ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('XEL', 'Xcel Energy Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('XES', 'State Street SPDR S&P Oil & Gas Equipment & Services ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLAB', 'Exascale Labs Holdings Inc.', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('XLB', 'State Street Materials Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLC', 'State Street Communication Services Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLE', 'State Street Energy Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLF', 'State Street Financial Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLI', 'State Street Industrial Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLK', 'State Street Technology Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLP', 'State Street Consumer Staples Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLRE', 'State Street Real Estate Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLU', 'State Street Utilities Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLV', 'State Street Health Care Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XLY', 'State Street Consumer Discretionary Select Sector SPDR ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XMHQ', 'Invesco S&P MidCap Quality ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XOM', 'ExxonMobil Holdings Corporation', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('XRN', 'Chiron Real Estate Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('XSW', 'State Street SPDR S&P Software & Services ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XTPT', 'Xtra Energy Corp.', 'EQUITY_US', 'OTC MARKETS OTCID', 'USD', TRUE),
    ('XYL', 'Xylem Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('XYLD', 'Global X S&P 500 Covered Call ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('XYZ', 'Block, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('YSS', 'York Space Systems, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('YUM', 'Yum! Brands, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('YYAI', 'AiRWA Inc.', 'EQUITY_US', 'NASDAQCM', 'USD', TRUE),
    ('ZAZZT', 'ZAZZT', 'EQUITY_US', 'NASDAQGM', 'USD', TRUE),
    ('ZBH', 'Zimmer Biomet Holdings, Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE),
    ('ZBRA', 'Zebra Technologies Corporation', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ZD', 'Ziff Davis, Inc.', 'EQUITY_US', 'NASDAQGS', 'USD', TRUE),
    ('ZECP', 'Zacks Earnings Consistent Portfolio ETF', 'EQUITY_US', 'CBOE US', 'USD', TRUE),
    ('ZHIXF', 'Zhixin Group Holding Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ZIG', 'The Acquirers Fund ETF', 'EQUITY_US', 'NYSEARCA', 'USD', TRUE),
    ('ZMSPF', 'Zecotek Photonics Inc.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ZNKKY', 'ZENKOKU HOSHO Co.,Ltd.', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ZSHGY', 'Zhongsheng Group Holdings Limited', 'EQUITY_US', 'OTC MARKETS OTCPK', 'USD', TRUE),
    ('ZTS', 'Zoetis Inc.', 'EQUITY_US', 'NYSE', 'USD', TRUE);

-- ID 15 (WIPRO.NS) backs the THREEB_INSTRUMENT_NOT_TRADEABLE rejected order below
UPDATE instruments SET tradable = FALSE WHERE instrument_id = 15;

-- ==========================================
-- 3. HOLDINGS (Original for User 1 + Expanded for User 2)
-- ==========================================
INSERT INTO holdings (user_id, instrument_id, quantity) VALUES

    -- User 2 (Jamie Lee)
    (1, 1, 15),    -- AAPL
    (1, 2, 25),    -- RELIANCE.NS
    (1, 3, 8),     -- MSFT
    (1, 4, 12),    -- GOOGL
    (1, 6, 40),    -- NVDA
    (1, 7, 0),     -- TSLA (sold off completely; good edge case for 0 quantity)
    (1, 8, 120),   -- TM
    (1, 10, 18),   -- AZN
    (1, 12, 30),   -- TCS.NS
    (1, 14, 50),   -- HDFCBANK.NS
    (1, 16, 2),    -- X:BTC-USD
    (1, 17, 14),   -- X:ETH-USD
    (1, 18, 85),   -- X:SOL-USD

    -- Users 3-8: net quantity of their FILLED orders in section 4
    (3, 6, 35),    -- Priya: NVDA
    (3, 1, 40),    -- Priya: AAPL
    (3, 7, 37),    -- Priya: TSLA
    (3, 3, 30),    -- Priya: MSFT
    (4, 16, 2),    -- Marcus: X:BTC-USD
    (4, 17, 5),    -- Marcus: X:ETH-USD
    (4, 18, 40),   -- Marcus: X:SOL-USD
    (5, 4, 15),    -- Elena: GOOGL
    (5, 5, 40),    -- Elena: AMZN
    (5, 2, 15),    -- Elena: RELIANCE.NS
    (5, 3, 5),     -- Elena: MSFT
    (6, 8, 30),    -- Daniel: TM
    (6, 9, 60),    -- Daniel: BP
    (6, 10, 25),   -- Daniel: AZN
    (6, 11, 60),   -- Daniel: UL
    (7, 12, 10),   -- Sofia: TCS.NS
    (7, 13, 30),   -- Sofia: INFY.NS
    (7, 14, 25),   -- Sofia: HDFCBANK.NS
    (8, 1, 5),     -- Kenji: AAPL
    (8, 20, 200);  -- Kenji: X:DOT-USD

-- ==========================================
-- 4. ORDER LOG (Original for User 1 + Comprehensive History for User 2)
-- ==========================================
INSERT INTO order_log (
    user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price
) VALUES

    -- User 2 (Jamie Lee) - Historical Filled Orders (BUY & SELL across asset classes)
    (1, 2, 'FILLED', NULL, 'BUY', 30, CURRENT_TIMESTAMP - INTERVAL '90 days', CURRENT_TIMESTAMP - INTERVAL '90 days' + INTERVAL '2 seconds', 1410.00000000),
    (1, 2, 'FILLED', NULL, 'SELL', 5, CURRENT_TIMESTAMP - INTERVAL '85 days', CURRENT_TIMESTAMP - INTERVAL '85 days' + INTERVAL '1 second', 1450.00000000),
    (1, 1, 'FILLED', NULL, 'BUY', 10, CURRENT_TIMESTAMP - INTERVAL '80 days', CURRENT_TIMESTAMP - INTERVAL '80 days' + INTERVAL '3 seconds', 175.25000000),
    (1, 1, 'FILLED', NULL, 'BUY', 5, CURRENT_TIMESTAMP - INTERVAL '72 days', CURRENT_TIMESTAMP - INTERVAL '72 days' + INTERVAL '1 second', 182.40000000),
    (1, 3, 'FILLED', NULL, 'BUY', 8, CURRENT_TIMESTAMP - INTERVAL '68 days', CURRENT_TIMESTAMP - INTERVAL '68 days' + INTERVAL '4 seconds', 415.00000000),
    (1, 4, 'FILLED', NULL, 'BUY', 12, CURRENT_TIMESTAMP - INTERVAL '60 days', CURRENT_TIMESTAMP - INTERVAL '60 days' + INTERVAL '2 seconds', 164.80000000),
    (1, 6, 'FILLED', NULL, 'BUY', 50, CURRENT_TIMESTAMP - INTERVAL '55 days', CURRENT_TIMESTAMP - INTERVAL '55 days' + INTERVAL '1 second', 118.50000000),
    (1, 6, 'FILLED', NULL, 'SELL', 10, CURRENT_TIMESTAMP - INTERVAL '48 days', CURRENT_TIMESTAMP - INTERVAL '48 days' + INTERVAL '2 seconds', 132.00000000),
    (1, 7, 'FILLED', NULL, 'BUY', 15, CURRENT_TIMESTAMP - INTERVAL '45 days', CURRENT_TIMESTAMP - INTERVAL '45 days' + INTERVAL '2 seconds', 210.00000000),
    (1, 7, 'FILLED', NULL, 'SELL', 15, CURRENT_TIMESTAMP - INTERVAL '40 days', CURRENT_TIMESTAMP - INTERVAL '40 days' + INTERVAL '1 second', 238.75000000),
    (1, 8, 'FILLED', NULL, 'BUY', 120, CURRENT_TIMESTAMP - INTERVAL '36 days', CURRENT_TIMESTAMP - INTERVAL '36 days' + INTERVAL '5 seconds', 195.00000000),
    (1, 10, 'FILLED', NULL, 'BUY', 18, CURRENT_TIMESTAMP - INTERVAL '32 days', CURRENT_TIMESTAMP - INTERVAL '32 days' + INTERVAL '2 seconds', 75.40000000),
    (1, 12, 'FILLED', NULL, 'BUY', 30, CURRENT_TIMESTAMP - INTERVAL '28 days', CURRENT_TIMESTAMP - INTERVAL '28 days' + INTERVAL '3 seconds', 3890.00000000),
    (1, 14, 'FILLED', NULL, 'BUY', 50, CURRENT_TIMESTAMP - INTERVAL '25 days', CURRENT_TIMESTAMP - INTERVAL '25 days' + INTERVAL '2 seconds', 1620.50000000),
    (1, 16, 'FILLED', NULL, 'BUY', 2, CURRENT_TIMESTAMP - INTERVAL '21 days', CURRENT_TIMESTAMP - INTERVAL '21 days' + INTERVAL '1 second', 64250.00000000),
    (1, 17, 'FILLED', NULL, 'BUY', 20, CURRENT_TIMESTAMP - INTERVAL '18 days', CURRENT_TIMESTAMP - INTERVAL '18 days' + INTERVAL '1 second', 3120.00000000),
    (1, 17, 'FILLED', NULL, 'SELL', 6, CURRENT_TIMESTAMP - INTERVAL '14 days', CURRENT_TIMESTAMP - INTERVAL '14 days' + INTERVAL '1 second', 3390.25000000),
    (1, 18, 'FILLED', NULL, 'BUY', 85, CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '10 days' + INTERVAL '1 second', 148.60000000),

    -- User 2 (Jamie Lee) - Rejected Orders (Testing all failure reasons in CHECK constraint)
    (1, 16, 'REJECTED', 'SIX_INSUFFICIENT_FUNDS', 'BUY', 10, CURRENT_TIMESTAMP - INTERVAL '19 days', NULL, 65000.00000000),
    (1, 1, 'REJECTED', 'SEVEN_INSUFFICIENT_HOLDINGS', 'SELL', 500, CURRENT_TIMESTAMP - INTERVAL '15 days', NULL, 192.00000000),
    (1, 999, 'REJECTED', 'THREEA_NONEXISTENT_ITEM', 'BUY', 5, CURRENT_TIMESTAMP - INTERVAL '12 days', NULL, 100.00000000),
    (1, 15, 'REJECTED', 'THREEB_INSTRUMENT_NOT_TRADEABLE', 'BUY', 25, CURRENT_TIMESTAMP - INTERVAL '9 days', NULL, 540.00000000),
    (1, 5, 'REJECTED', 'CANCELLED_BY_CUSTOMER', 'BUY', 10, CURRENT_TIMESTAMP - INTERVAL '7 days', NULL, 186.20000000),
    (1, 9, 'REJECTED', 'TWO_CUSTOMER_NOT_ACTIVE', 'BUY', 40, CURRENT_TIMESTAMP - INTERVAL '5 days', NULL, 35.95000000),
    (1, 11, 'REJECTED', 'NOT_A_CUSTOMER', 'BUY', 12, CURRENT_TIMESTAMP - INTERVAL '4 days', NULL, 60.10000000),

    -- User 2 (Jamie Lee) - Recent Open / In-Flight Orders (ACCEPTED & SUBMITTED)
    (1, 5, 'ACCEPTED', NULL, 'BUY', 7, CURRENT_TIMESTAMP - INTERVAL '3 hours', NULL, 188.00000000),
    (1, 13, 'ACCEPTED', NULL, 'BUY', 15, CURRENT_TIMESTAMP - INTERVAL '2 hours', NULL, 1510.00000000),
    (1, 19, 'ACCEPTED', NULL, 'BUY', 500, CURRENT_TIMESTAMP - INTERVAL '90 minutes', NULL, 0.45200000),
    (1, 6, 'SUBMITTED', NULL, 'SELL', 5, CURRENT_TIMESTAMP - INTERVAL '30 minutes', NULL, 141.25000000),
    (1, 20, 'SUBMITTED', NULL, 'BUY', 100, CURRENT_TIMESTAMP - INTERVAL '10 minutes', NULL, 7.15000000),
    (1, 1, 'SUBMITTED', NULL, 'BUY', 3, CURRENT_TIMESTAMP - INTERVAL '2 minutes', NULL, 195.80000000);

-- Users 3-8: FILLED orders from earlier in the last 7 days (older than today).
-- Executed 2 seconds after submission.
INSERT INTO order_log (
    user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price
)
SELECT t.user_id, t.instrument_id, 'FILLED', NULL, t.side, t.quantity,
       CURRENT_TIMESTAMP - t.age, CURRENT_TIMESTAMP - t.age + INTERVAL '2 seconds', t.price
FROM (VALUES
    -- Priya Nair (3)
    (3, 6,  'BUY',  40, 120.50000000,  INTERVAL '6 days 20 hours'),
    (3, 1,  'BUY',  60, 178.00000000,  INTERVAL '6 days 2 hours'),
    (3, 6,  'SELL', 15, 131.25000000,  INTERVAL '5 days 8 hours'),
    (3, 7,  'BUY',  25, 215.00000000,  INTERVAL '4 days 3 hours'),
    (3, 6,  'BUY',  10, 134.10000000,  INTERVAL '3 days 4 hours'),
    (3, 1,  'SELL', 20, 191.40000000,  INTERVAL '26 hours'),
    -- Marcus Johnson (4)
    (4, 16, 'BUY',  1,  63800.00000000, INTERVAL '6 days 6 hours'),
    (4, 17, 'BUY',  8,  3050.00000000,  INTERVAL '5 days 14 hours'),
    (4, 17, 'SELL', 3,  3310.00000000,  INTERVAL '4 days 9 hours'),
    (4, 18, 'BUY',  40, 150.20000000,   INTERVAL '2 days 6 hours'),
    -- Elena Petrova (5)
    (5, 4,  'BUY',  20, 163.40000000,  INTERVAL '6 days 15 hours'),
    (5, 5,  'BUY',  30, 181.25000000,  INTERVAL '5 days 20 hours'),
    (5, 4,  'SELL', 5,  170.00000000,  INTERVAL '3 days 12 hours'),
    (5, 5,  'BUY',  10, 188.60000000,  INTERVAL '2 days'),
    (5, 2,  'BUY',  15, 1425.00000000, INTERVAL '27 hours'),
    -- Daniel Okafor (6)
    (6, 8,  'BUY',  50, 196.00000000,  INTERVAL '6 days 10 hours'),
    (6, 9,  'BUY',  100, 34.80000000,  INTERVAL '6 days 1 hour'),
    (6, 8,  'SELL', 20, 205.50000000,  INTERVAL '5 days 3 hours'),
    (6, 10, 'BUY',  25, 74.90000000,   INTERVAL '4 days 18 hours'),
    (6, 9,  'SELL', 40, 36.10000000,   INTERVAL '3 days 2 hours'),
    -- Sofia Alvarez (7)
    (7, 12, 'BUY',  10, 3880.00000000, INTERVAL '6 days 18 hours'),
    (7, 13, 'BUY',  40, 1590.00000000, INTERVAL '5 days 12 hours'),
    (7, 14, 'BUY',  25, 1635.00000000, INTERVAL '2 days')
) AS t(user_id, instrument_id, side, quantity, price, age);

-- Users 3-8: FILLED orders timestamped TODAY. frac places each order that fraction of the way between
-- midnight and now, so it is always today and never in the future, whenever the data is loaded.
INSERT INTO order_log (
    user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price
)
SELECT t.user_id, t.instrument_id, 'FILLED', NULL, t.side, t.quantity,
       date_trunc('day', CURRENT_TIMESTAMP) + (CURRENT_TIMESTAMP - date_trunc('day', CURRENT_TIMESTAMP)) * t.frac,
       date_trunc('day', CURRENT_TIMESTAMP) + (CURRENT_TIMESTAMP - date_trunc('day', CURRENT_TIMESTAMP)) * t.frac + INTERVAL '2 seconds',
       t.price
FROM (VALUES
    (3, 7,  'BUY',  12, 240.80000000,  0.35),   -- Priya: TSLA
    (3, 3,  'BUY',  30, 421.50000000,  0.80),   -- Priya: MSFT
    (4, 16, 'BUY',  1,  65100.00000000, 0.55),  -- Marcus: X:BTC-USD
    (5, 3,  'BUY',  5,  423.10000000,  0.90),   -- Elena: MSFT
    (6, 11, 'BUY',  60, 59.70000000,   0.25),   -- Daniel: UL
    (7, 13, 'SELL', 10, 1612.00000000, 0.70),   -- Sofia: INFY.NS
    (8, 1,  'BUY',  5,  192.10000000,  0.60),   -- Kenji: AAPL
    (8, 20, 'BUY',  200, 7.20000000,   0.85)    -- Kenji: X:DOT-USD
) AS t(user_id, instrument_id, side, quantity, price, frac);

-- Non-FILLED orders for the same users; the dashboard should ignore these.
INSERT INTO order_log (
    user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price
) VALUES
    (3, 6, 'ACCEPTED',  NULL,                        'BUY',  10, CURRENT_TIMESTAMP - INTERVAL '5 minutes',  NULL, 136.00000000),
    (4, 16, 'REJECTED', 'SIX_INSUFFICIENT_FUNDS',    'BUY',  5,  CURRENT_TIMESTAMP - INTERVAL '1 hour',     NULL, 65500.00000000),
    (6, 11, 'SUBMITTED', NULL,                       'SELL', 20, CURRENT_TIMESTAMP - INTERVAL '15 minutes', NULL, 60.10000000),
    (7, 13, 'REJECTED', 'FOUR_INSUFFICIENT_QUANTITY', 'SELL', 500, CURRENT_TIMESTAMP - INTERVAL '8 hours',  NULL, 1620.00000000);

-- ==========================================
-- 5. GENERATED CLIENTS (80 customers, 1 day to 3 years old) WITH TRADES SPREAD ACROSS THEIR LIFETIME
-- Everything is relative to the load time, so the data always ends at "now". setseed makes each load repeatable.
-- Orders land on weekdays inside market hours (9:30 AM - 4 PM ET), prices drift upward over the 3 years,
-- and holdings are derived from the generated FILLED orders so the two always agree.
-- ==========================================
SELECT setseed(0.42);

-- Clients 1-6 sign up one per day over the last week, the rest spread from 7 days to 3 years (denser when recent).
INSERT INTO users (first_name, last_name, email, user_password, user_role, cash, created_at)
SELECT n.first_name, n.last_name, lower(n.first_name || '.' || n.last_name || '@example.test'),
       '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER',
       round((5000 + random() * 145000)::numeric, 2),
       CURRENT_TIMESTAMP
         - (CASE WHEN g.i <= 6 THEN g.i ELSE 7 + round(1088 * power((g.i - 7) / 73.0, 1.25))::int END) * INTERVAL '1 day'
         - (CASE WHEN g.i = 1 THEN 0 ELSE random() * 12 END) * INTERVAL '1 hour'
FROM generate_series(1, 80) AS g(i)
CROSS JOIN LATERAL (SELECT
    (ARRAY['Liam','Olivia','Noah','Emma','Oliver','Ava','Elijah','Sophia','Lucas','Isabella',
           'Mason','Mia','Ethan','Amelia','Logan','Harper','James','Evelyn','Aiden','Abigail',
           'Henry','Emily','Jacob','Ella','Wyatt','Scarlett','Owen','Grace','Caleb','Chloe',
           'Isaac','Nora','Julian','Hazel','Leo','Zoe','Mateo','Layla','Nathan','Ruby'])[(g.i * 11) % 40 + 1] AS first_name,
    (ARRAY['Anderson','Bennett','Carter','Delgado','Edwards','Fischer','Gallagher','Hayes','Iyer','Jensen',
           'Kowalski','Lindqvist','Morales','Nakamura','Ortega','Patel','Quinn','Rossi','Sato','Thompson',
           'Underwood','Vasquez','Walker','Xu','Yilmaz','Zhang','Abbott','Brennan','Cho','Dubois',
           'Eriksen','Fernandez','Grant','Hoffman','Ito','Jackson','Kim'])[(g.i * 7) % 37 + 1] AS last_name
) AS n
ORDER BY g.i;

-- The 80 clients just inserted are the highest user ids, in sign-up-index order.
CREATE TEMP TABLE seed_clients AS
SELECT u.user_id, u.created_at,
       floor(extract(epoch FROM (CURRENT_TIMESTAMP - u.created_at)) / 86400)::int AS age_days,
       row_number() OVER (ORDER BY u.user_id) AS idx
FROM (SELECT user_id, created_at FROM users ORDER BY user_id DESC LIMIT 80) u;

-- Tradable US equities and crypto the generated clients pick from. Each client favours 5 of these 15 (slot).
CREATE TEMP TABLE seed_instruments (instrument_id INT, base NUMERIC, qty_lo INT, qty_hi INT, slot INT);
INSERT INTO seed_instruments (instrument_id, base, qty_lo, qty_hi, slot) VALUES
    (1,  190,      2,   40,   0),   -- AAPL
    (3,  415,      1,   20,   1),   -- MSFT
    (4,  165,      2,   40,   2),   -- GOOGL
    (5,  188,      2,   40,   3),   -- AMZN
    (6,  135,      5,   80,   4),   -- NVDA
    (7,  235,      2,   40,   5),   -- TSLA
    (8,  195,      2,   40,   6),   -- TM
    (9,  36,       20,  200,  7),   -- BP
    (10, 75,       5,   100,  8),   -- AZN
    (11, 60,       5,   100,  9),   -- UL
    (16, 64000,    1,   3,    10),  -- X:BTC-USD
    (17, 3300,     1,   10,   11),  -- X:ETH-USD
    (18, 150,      5,   80,   12),  -- X:SOL-USD
    (19, 0.45,     200, 3000, 13),  -- X:ADA-USD
    (20, 7.15,     20,  300,  14);  -- X:DOT-USD

-- One row per planned BUY. Older clients trade more, and trades skew toward recent days.
CREATE TEMP TABLE seed_plan AS
SELECT c.user_id, c.created_at,
       floor(c.age_days * power(random(), 1.3))::int AS days_ago,
       ((c.idx * 3 + floor(random() * 5)::int * 4) % 15)::int AS slot,
       random() AS r_time, random() AS r_price, random() AS r_qty
FROM seed_clients c
CROSS JOIN LATERAL generate_series(1, LEAST(40, 4 + c.age_days / 25)) AS n(k);

-- Resolve each BUY to a weekday market-hours timestamp after the client signed up and not in the future.
-- The r_* columns feed the optional SELL that follows (about 45 percent of buys are partly sold later).
CREATE TEMP TABLE seed_buys AS
SELECT s.user_id, s.instrument_id, s.qty, s.price, s.trade_day, s.trade_ts,
       random() AS r_sell, random() AS r_gap, random() AS r_time2, random() AS r_price2, random() AS r_qty2
FROM (
    SELECT p.user_id, p.created_at, i.instrument_id,
           i.qty_lo + floor(p.r_qty * (i.qty_hi - i.qty_lo + 1))::int AS qty,
           round((i.base * (0.55 + 0.45 * (1 - p.days_ago / 1095.0)) * (0.94 + 0.12 * p.r_price))::numeric,
                 CASE WHEN i.base < 1 THEN 4 ELSE 2 END) AS price,
           d.trade_day,
           ((d.trade_day + TIME '09:30') + power(p.r_time, 1.6) * INTERVAL '389 minutes') AT TIME ZONE 'America/New_York' AS trade_ts
    FROM seed_plan p
    JOIN seed_instruments i ON i.slot = p.slot
    CROSS JOIN LATERAL (
        SELECT x.d0 - CASE EXTRACT(ISODOW FROM x.d0)::int WHEN 6 THEN 1 WHEN 7 THEN 2 ELSE 0 END AS trade_day
        FROM (SELECT (now() AT TIME ZONE 'America/New_York')::date - p.days_ago AS d0) x
    ) d
) s
WHERE s.trade_ts > s.created_at AND s.trade_ts < now() - INTERVAL '1 minute';

INSERT INTO order_log (user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
SELECT user_id, instrument_id, 'FILLED', NULL, 'BUY', qty, trade_ts, trade_ts + INTERVAL '2 seconds', price
FROM seed_buys;

-- Each SELL is for at most the quantity of the BUY it follows, so holdings can never go negative.
INSERT INTO order_log (user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
SELECT x.user_id, x.instrument_id, 'FILLED', NULL, 'SELL', x.sell_qty, x.sell_ts, x.sell_ts + INTERVAL '2 seconds', x.sell_price
FROM (
    SELECT b.user_id, b.instrument_id,
           GREATEST(1, floor(b.qty * (0.3 + 0.7 * b.r_qty2))::int) AS sell_qty,
           round((i.base * (0.55 + 0.45 * (1 - ((now() AT TIME ZONE 'America/New_York')::date - d.sell_day) / 1095.0))
                  * (0.94 + 0.12 * b.r_price2))::numeric, CASE WHEN i.base < 1 THEN 4 ELSE 2 END) AS sell_price,
           ((d.sell_day + TIME '09:30') + power(b.r_time2, 1.6) * INTERVAL '389 minutes') AT TIME ZONE 'America/New_York' AS sell_ts
    FROM seed_buys b
    JOIN seed_instruments i ON i.instrument_id = b.instrument_id
    CROSS JOIN LATERAL (
        SELECT y.raw_day + CASE EXTRACT(ISODOW FROM y.raw_day)::int WHEN 6 THEN 2 WHEN 7 THEN 1 ELSE 0 END AS sell_day
        FROM (SELECT b.trade_day + (1 + floor(b.r_gap * 90)::int) AS raw_day) y
    ) d
    WHERE b.r_sell < 0.45
) x
WHERE x.sell_ts < now() - INTERVAL '1 minute';

INSERT INTO holdings (user_id, instrument_id, quantity)
SELECT o.user_id, o.instrument_id, SUM(CASE o.side WHEN 'BUY' THEN o.quantity ELSE -o.quantity END)
FROM order_log o
WHERE o.status_id = 'FILLED' AND o.user_id IN (SELECT user_id FROM seed_clients)
GROUP BY o.user_id, o.instrument_id
HAVING SUM(CASE o.side WHEN 'BUY' THEN o.quantity ELSE -o.quantity END) > 0;

DROP TABLE seed_buys;
DROP TABLE seed_plan;
DROP TABLE seed_instruments;
DROP TABLE seed_clients;

-- ==========================================
-- 5b. DEMO CLIENTS WITH A YEAR OF HAND-DESIGNED TRADE HISTORY (password: pass)
--   Margaret Whitfield: conservative - dividend/defensive names, buy and hold, large cash cushion
--   Omar Haddad:        balanced     - diversified large caps plus a little ETH, periodic rebalancing
--   Tyler Brooks:       aggressive   - TSLA/NVDA and crypto, frequent large swings in and out
-- Loaded after the generated clients so they are not caught by the "80 highest ids" lookup above.
-- Cash is the starting balance minus net trade cash flow; holdings are derived from the FILLED orders.
-- ==========================================
INSERT INTO users (first_name, last_name, email, user_password, user_role, cash, created_at) VALUES
    ('Margaret', 'Whitfield', 'margaret.whitfield@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 150000, CURRENT_TIMESTAMP - INTERVAL '370 days'),
    ('Omar', 'Haddad', 'omar.haddad@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 90000, CURRENT_TIMESTAMP - INTERVAL '370 days'),
    ('Tyler', 'Brooks', 'tyler.brooks@example.test', '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.', 'CUSTOMER', 250000, CURRENT_TIMESTAMP - INTERVAL '370 days');

-- mult nudges each fill price around the instrument's trend so the profiles show different P&L.
CREATE TEMP TABLE demo_trades (client CHAR(1), symbol VARCHAR(32), side VARCHAR(4), qty INT, days_ago INT, mult NUMERIC);
INSERT INTO demo_trades (client, symbol, side, qty, days_ago, mult) VALUES
    -- Margaret (C)
    ('C', 'UL',   'BUY',  150, 350, 1.00), ('C', 'BP',   'BUY',  300, 350, 1.00),
    ('C', 'AZN',  'BUY',  120, 345, 1.00), ('C', 'TM',   'BUY',   60, 340, 1.00),
    ('C', 'MSFT', 'BUY',   20, 330, 1.00), ('C', 'AAPL', 'BUY',   50, 300, 0.99),
    ('C', 'UL',   'BUY',   80, 270, 1.01), ('C', 'AZN',  'BUY',   40, 240, 1.00),
    ('C', 'BP',   'BUY',  200, 210, 0.98), ('C', 'MSFT', 'BUY',   10, 180, 1.02),
    ('C', 'BP',   'SELL', 100, 150, 1.03), ('C', 'AAPL', 'BUY',   30, 120, 1.00),
    ('C', 'TM',   'BUY',   30,  90, 1.01), ('C', 'UL',   'SELL',  50,  60, 1.02),
    ('C', 'AZN',  'BUY',   25,  30, 1.00), ('C', 'MSFT', 'BUY',    5,  12, 1.00),
    -- Omar (B)
    ('B', 'AAPL', 'BUY',   40, 360, 1.00), ('B', 'MSFT', 'BUY',   15, 355, 1.00),
    ('B', 'GOOGL','BUY',   40, 350, 0.98), ('B', 'AMZN', 'BUY',   30, 330, 1.00),
    ('B', 'NVDA', 'BUY',   60, 300, 0.95), ('B', 'AZN',  'BUY',   50, 290, 1.00),
    ('B', 'ETH',  'BUY',    3, 270, 0.95), ('B', 'TM',   'BUY',   25, 250, 1.00),
    ('B', 'NVDA', 'SELL',  20, 225, 1.10), ('B', 'AAPL', 'BUY',   20, 210, 1.02),
    ('B', 'GOOGL','BUY',   20, 195, 1.00), ('B', 'ETH',  'SELL',   1, 180, 1.08),
    ('B', 'MSFT', 'BUY',    8, 165, 1.00), ('B', 'AMZN', 'SELL',  10, 150, 1.05),
    ('B', 'NVDA', 'BUY',   25, 135, 1.00), ('B', 'AMZN', 'BUY',   15, 120, 0.98),
    ('B', 'AAPL', 'SELL',  15, 105, 1.06), ('B', 'AZN',  'BUY',   30,  90, 1.00),
    ('B', 'GOOGL','SELL',  15,  75, 1.04), ('B', 'ETH',  'BUY',    2,  60, 1.00),
    ('B', 'NVDA', 'SELL',  20,  45, 1.05), ('B', 'AAPL', 'BUY',   10,  30, 1.00),
    ('B', 'TM',   'SELL',  10,  18, 1.02), ('B', 'MSFT', 'BUY',    4,   7, 1.00),
    -- Tyler (A)
    ('A', 'TSLA', 'BUY',   60, 358, 0.95), ('A', 'NVDA', 'BUY',  120, 350, 1.05),
    ('A', 'SOL',  'BUY',  200, 340, 0.90), ('A', 'ADA',  'BUY',15000, 330, 1.10),
    ('A', 'ETH',  'BUY',    8, 320, 1.00), ('A', 'SOL',  'SELL',  80, 310, 1.20),
    ('A', 'DOT',  'BUY', 1500, 300, 0.95), ('A', 'TSLA', 'SELL',  30, 285, 1.10),
    ('A', 'BTC',  'BUY',    1, 275, 0.92), ('A', 'ADA',  'SELL',6000, 260, 1.15),
    ('A', 'TSLA', 'BUY',   40, 250, 0.85), ('A', 'NVDA', 'SELL',  60, 240, 1.12),
    ('A', 'SOL',  'BUY',  150, 228, 1.00), ('A', 'ETH',  'SELL',   4, 215, 0.90),
    ('A', 'NVDA', 'BUY',   80, 200, 0.90), ('A', 'DOT',  'SELL', 600, 190, 1.20),
    ('A', 'ADA',  'BUY',10000, 180, 0.90), ('A', 'TSLA', 'SELL',  50, 170, 0.95),
    ('A', 'ETH',  'BUY',    6, 160, 1.05), ('A', 'SOL',  'SELL', 120, 150, 1.10),
    ('A', 'TSLA', 'BUY',   70, 140, 1.00), ('A', 'BTC',  'SELL',   1, 120, 1.15),
    ('A', 'SOL',  'BUY',  100, 110, 0.88), ('A', 'NVDA', 'SELL',  90, 100, 1.08),
    ('A', 'DOT',  'BUY', 1000,  90, 1.00), ('A', 'ADA',  'SELL',9000,  80, 0.85),
    ('A', 'BTC',  'BUY',    1,  70, 1.00), ('A', 'TSLA', 'SELL',  60,  60, 1.10),
    ('A', 'NVDA', 'BUY',   60,  50, 0.95), ('A', 'ETH',  'SELL',   5,  40, 1.05),
    ('A', 'ADA',  'BUY',12000,  30, 1.00), ('A', 'SOL',  'SELL', 110,  21, 0.92),
    ('A', 'TSLA', 'BUY',   40,  14, 0.90), ('A', 'DOT',  'SELL', 800,   8, 1.10),
    ('A', 'ETH',  'BUY',    4,   4, 1.00), ('A', 'NVDA', 'SELL',  40,   2, 1.00);

CREATE TEMP TABLE demo_orders AS
SELECT u.user_id, i.instrument_id, t.side, t.qty,
       round((b.base * (0.85 + 0.15 * (1 - t.days_ago / 365.0)) * t.mult)::numeric,
             CASE WHEN b.base < 1 THEN 4 ELSE 2 END) AS price,
       (((d.trade_day + TIME '09:35') + ((t.days_ago * 37 + t.qty) % 330) * INTERVAL '1 minute')
           AT TIME ZONE 'America/New_York') AS ts
FROM demo_trades t
JOIN (VALUES ('C', 'margaret.whitfield@example.test'), ('B', 'omar.haddad@example.test'),
             ('A', 'tyler.brooks@example.test')) c(client, email) ON c.client = t.client
JOIN users u ON u.email = c.email
JOIN (VALUES ('AAPL', 190.0), ('MSFT', 415.0), ('GOOGL', 165.0), ('AMZN', 188.0), ('NVDA', 135.0),
             ('TSLA', 235.0), ('TM', 195.0), ('BP', 36.0), ('AZN', 75.0), ('UL', 60.0),
             ('BTC', 64000.0), ('ETH', 3300.0), ('SOL', 150.0), ('ADA', 0.45), ('DOT', 7.15)) b(sym, base)
     ON b.sym = t.symbol
JOIN instruments i ON i.symbol = CASE WHEN t.symbol IN ('BTC', 'ETH', 'SOL', 'ADA', 'DOT')
                                      THEN 'X:' || t.symbol || '-USD' ELSE t.symbol END
CROSS JOIN LATERAL (
    SELECT x.d0 - CASE WHEN t.symbol IN ('BTC', 'ETH', 'SOL', 'ADA', 'DOT') THEN 0
                       ELSE CASE EXTRACT(ISODOW FROM x.d0)::int WHEN 6 THEN 1 WHEN 7 THEN 2 ELSE 0 END END AS trade_day
    FROM (SELECT (now() AT TIME ZONE 'America/New_York')::date - t.days_ago AS d0) x
) d;

INSERT INTO order_log (user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
SELECT user_id, instrument_id, 'FILLED', NULL, side, qty, ts, ts + INTERVAL '2 seconds', price
FROM demo_orders;

INSERT INTO holdings (user_id, instrument_id, quantity)
SELECT user_id, instrument_id, SUM(CASE side WHEN 'BUY' THEN qty ELSE -qty END)
FROM demo_orders
GROUP BY user_id, instrument_id
HAVING SUM(CASE side WHEN 'BUY' THEN qty ELSE -qty END) > 0;

UPDATE users u
SET cash = u.cash - (SELECT SUM(CASE o.side WHEN 'BUY' THEN o.qty * o.price ELSE -o.qty * o.price END)
                     FROM demo_orders o WHERE o.user_id = u.user_id)
WHERE u.user_id IN (SELECT user_id FROM demo_orders);

DROP TABLE demo_orders;
DROP TABLE demo_trades;

-- ==========================================
-- 6. LAST DAY PORTFOLIO VALUE (customers only)
-- Seeded as cash + holdings valued at each instrument's most recent FILLED price.
-- ==========================================
-- UPDATE users u
-- SET last_day_portfolio_value = u.cash + COALESCE((
--     SELECT SUM(h.quantity * (
--         SELECT o.price FROM order_log o
--         WHERE o.instrument_id = h.instrument_id AND o.status_id = 'FILLED'
--         ORDER BY o.executed_at DESC NULLS LAST LIMIT 1))
--     FROM holdings h
--     WHERE h.user_id = u.user_id), 0)
-- WHERE u.user_role = 'CUSTOMER';

-- -- Demo clients: previous-day value is the current value backed out by a realistic one-day move
-- -- (conservative +0.4%, balanced -0.8%, aggressive +3.2%), so the dashboard change stays small.
-- UPDATE users u
-- SET last_day_portfolio_value = round((u.last_day_portfolio_value / (1 + d.pct))::numeric, 2)
-- FROM (VALUES ('margaret.whitfield@example.test', 0.004),
--              ('omar.haddad@example.test', -0.008),
--              ('tyler.brooks@example.test', 0.032)) d(email, pct)
-- WHERE u.email = d.email;

-- ==========================================
-- 7. YEAR-LONG CLIENT SIGN-UP DISTRIBUTION AND TRADES
-- 1,200 customer accounts with a varied daily sign-up count and two trades each.
-- The varied daily counts support the New clients chart at every time range.
-- ==========================================
-- Convert accounts from the earlier synthetic naming scheme in-place on reruns.
WITH old_seed AS (
    SELECT user_id, substring(email FROM 'year-seed-client-([0-9]+)')::int AS n
    FROM users
    WHERE email LIKE 'year-seed-client-%@example.test'
), named_seed AS (
    SELECT user_id, n,
           (ARRAY['Ava','Liam','Mia','Noah','Zoe','Ethan','Amara','Lucas','Isla','Caleb',
                                    'Nina','Mateo','Layla','Owen','Sofia','Eli','Chloe','Aiden','Maya','Leo',
                                    'Ruby','Julian','Aria','Theo','Elena','Miles','Naomi','Ezra','Grace','Kai',
                  'Leah','Isaac','Clara','Felix','Ivy','Adam','Hazel','Nico','Emma','Jude'])[((n - 1) % 40) + 1] AS first_name,
                     (ARRAY['Anderson','Bennett','Carter','Diaz','Edwards','Foster','Garcia','Hayes','Ibrahim','Jensen',
                                    'Kim','Lopez','Morris','Nguyen','Owens','Patel','Quinn','Reed','Singh','Turner',
                  'Usman','Vasquez','Walker','Xu','Young','Zhang','Brooks','Chen','Davis','Evans'])[((n - 1) / 40) + 1] AS last_name
    FROM old_seed
    WHERE n BETWEEN 1 AND 1200
)
UPDATE users u
SET first_name = s.first_name,
    last_name = s.last_name,
    email = lower(s.first_name || '.' || s.last_name || s.n || '@example.test')
FROM named_seed s
WHERE u.user_id = s.user_id;

WITH ranked_days AS (
    SELECT d.day_offset,
           row_number() OVER (ORDER BY md5(d.day_offset::text)) AS day_rank
    FROM generate_series(0, 364) AS d(day_offset)
), day_counts AS (
    SELECT day_offset,
           CASE
               WHEN day_rank <= 10 THEN 14
               WHEN day_rank <= 30 THEN 0
               WHEN day_rank <= 60 THEN 2
               WHEN day_rank <= 80 THEN 8
               WHEN day_rank <= 350 THEN 3
               ELSE 2
           END AS signups
    FROM ranked_days
), day_ranges AS (
    SELECT day_offset, signups,
           sum(signups) OVER (ORDER BY day_offset) AS last_account
    FROM day_counts
), account_dates AS (
    SELECT g.i,
           CURRENT_TIMESTAMP
             - (d.day_offset + (d.signups - (g.i - (d.last_account - d.signups))::numeric)
                / (d.signups + 1)) * INTERVAL '1 day' AS created_at
    FROM generate_series(1, 1200) AS g(i)
    JOIN day_ranges d
      ON d.signups > 0
     AND g.i > d.last_account - d.signups
     AND g.i <= d.last_account
)
INSERT INTO users (first_name, last_name, email, user_password, user_role, cash, created_at)
SELECT n.first_name, n.last_name,
       lower(n.first_name || '.' || n.last_name || a.i::text || '@example.test'),
       '$2a$12$I0Wa1PBHy2xmKbMOxzLSveJEHdge1dcE825Aa6pPG6WExcsJ3j/b.',
       'CUSTOMER', 10000, a.created_at
FROM account_dates a
CROSS JOIN LATERAL (
    SELECT (ARRAY['Ava','Liam','Mia','Noah','Zoe','Ethan','Amara','Lucas','Isla','Caleb',
                  'Nina','Mateo','Layla','Owen','Sofia','Eli','Chloe','Aiden','Maya','Leo',
                  'Ruby','Julian','Aria','Theo','Elena','Miles','Naomi','Ezra','Grace','Kai',
                  'Leah','Isaac','Clara','Felix','Ivy','Adam','Hazel','Nico','Emma','Jude'])[((a.i - 1) % 40) + 1] AS first_name,
           (ARRAY['Anderson','Bennett','Carter','Diaz','Edwards','Foster','Garcia','Hayes','Ibrahim','Jensen',
                  'Kim','Lopez','Morris','Nguyen','Owens','Patel','Quinn','Reed','Singh','Turner',
                  'Usman','Vasquez','Walker','Xu','Young','Zhang','Brooks','Chen','Davis','Evans'])[((a.i - 1) / 40) + 1] AS last_name
) n
-- Email includes the generated account number so repeated names remain unique.
ON CONFLICT (email) DO UPDATE
SET cash = EXCLUDED.cash,
    created_at = EXCLUDED.created_at;

-- Rebuild this generated cohort's history on every seed load, avoiding duplicate trades.
CREATE TEMP TABLE seed_year_clients AS
SELECT user_id, created_at,
       row_number() OVER (ORDER BY email)::int AS client_idx
FROM users
WHERE email ~ '[0-9]+@example\.test$';

DELETE FROM order_log
WHERE user_id IN (SELECT user_id FROM seed_year_clients);

-- Two filled trades per generated client, using only instruments marked tradable.
-- Trade timestamps follow each client's signup; amounts/prices are synthetic but positive.
INSERT INTO order_log (user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price)
SELECT c.user_id, i.instrument_id, 'FILLED', NULL, 'BUY',
       1 + ((c.client_idx + t.trade_idx * 3) % 10),
       c.created_at + (CURRENT_TIMESTAMP - c.created_at) * t.time_fraction,
       c.created_at + (CURRENT_TIMESTAMP - c.created_at) * t.time_fraction + INTERVAL '2 seconds',
       round((20 + i.instrument_id * 11.25)::numeric, 2)
FROM seed_year_clients c
CROSS JOIN (VALUES (1, 0.35::numeric), (2, 0.75::numeric)) AS t(trade_idx, time_fraction)
JOIN LATERAL (
    SELECT instrument_id
    FROM instruments
    WHERE tradable
    ORDER BY instrument_id
    OFFSET ((c.client_idx * 2 + t.trade_idx) % (SELECT count(*) FROM instruments WHERE tradable))
    LIMIT 1
) i ON TRUE;

DROP TABLE seed_year_clients;
