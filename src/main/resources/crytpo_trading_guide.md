Refactor the order execution, holdings, and UI order-entry logic for cryptocurrencies so that crypto assets trade natively as high-precision fractional units and quote-based amounts rather than whole-share integers like traditional equities.

### Context & Current Issue
Currently, the platform enforces integer/whole-unit share logic for all assets (e.g., forcing a user to buy `1 BTC` at `$60,000` instead of allowing fractional purchases like `$500` worth of BTC or `0.00833333 BTC`). Traditional equities should retain their existing share-based logic, while assets flagged/typed as `CRYPTO` must follow standard crypto exchange mechanics.

### Requirements to Implement

1. **Data Types & Precision (No Floating Point Math)**
   - Replace standard `float`/`number` arithmetic for crypto quantities, balances, and prices with arbitrary-precision decimal libraries (e.g., `Decimal.js` / `Big.js` in JS/TS, `Decimal` in Python) and high-precision fixed-point types in database schemas (e.g., `DECIMAL(36, 18)`).
   - Define asset-specific precision and step-size configurations (e.g., `8` decimals / `0.00000001` step size for `BTC`, `18` decimals for `ETH`, `6` decimals for `USDC`).
   - Always **truncate (round down)** calculated crypto quantities to the asset's maximum step size—never round up—to prevent ledger discrepancies.

2. **Order Entry & Sizing Logic (Base vs. Quote)**
   - Support **Quote-Denominated Orders** (buying/selling by fiat/USD amount, e.g., "Buy `$500` of BTC") as the default for crypto, while also allowing **Base-Denominated Orders** (e.g., "Buy `0.025` BTC").
   - Calculate quantities dynamically using the execution quote price:
     - `base_quantity = truncate(quote_amount / quote_price, asset_step_size)`
     - `quote_total = base_quantity * quote_price`
   - Remove any validation constraints that require `quantity >= 1` or integer-only step increments for crypto assets. Replace them with a minimum notional order value (e.g., minimum `$1.00` or `$5.00` USD equivalent).

3. **Holdings, Fees, and Cost Basis Updates**
   - **Buy Execution:** Validate the user has sufficient available quote balance (`USD`), deduct the `quote_total`, and credit `base_quantity` (net of any trading fees) to the user's crypto holding.
   - **Sell Execution:** Validate the user has sufficient available crypto balance (`available_quantity >= base_quantity`), deduct `base_quantity` from holdings, and credit `quote_total` (net of fees) to their quote balance. Include a "Sell 100% / Max" helper that liquidates the exact held decimal balance without leaving dust errors.
   - **Weighted Average Cost Basis:** Update the holding's average entry price on buys using:
     `new_avg_cost = ((old_qty * old_avg_cost) + (filled_qty * quote_price)) / (old_qty + filled_qty)`

4. **Frontend / UI Adjustments (if applicable in workspace)**
   - Update order ticket inputs to allow decimal entry up to the asset's step size and provide a toggle between entering an amount in **USD (Quote)** or **Asset Units (Base)**.
   - Format crypto balances cleanly in the UI (e.g., stripping trailing zeroes while preserving up to 8 significant decimal places).

### Instructions
- Inspect the attached/workspace files for order validation, trade execution, portfolio holdings models, and order form components.
- Isolate crypto logic cleanly (e.g., via an `assetType === 'CRYPTO'` check or strategy pattern) so existing stock trading functionality remains unbroken.
- Provide a summary of all modified files, database schema migrations needed, and edge cases handled.
