import json
import os
from pathlib import Path

import psycopg
from dotenv import load_dotenv

SCRIPT_DIR = Path(__file__).resolve().parent
load_dotenv(SCRIPT_DIR.parents[3] / ".env")

with open(SCRIPT_DIR / "symbols.json") as f:
    symbols = json.load(f)

# Same defaults as config/application.properties
with psycopg.connect(
    host=os.getenv("DB_HOST", "localhost"),
    port=5432,
    dbname="goldenGooseDb",
    user=os.getenv("DB_USER", "postgres"),
    password=os.getenv("DB_PASSWORD", "n3u3d4!")
) as conn:
    with conn.cursor() as cur:
        for symbol in symbols:
            print(symbol["name"])
            kind = symbol["type"].lower()
            if kind == "crypto":
                asset_class = "CRYPTO"
            elif kind == "fx":
                asset_class = "FX"
            else:
                asset_class = "EQUITY_IN" if symbol["market"] == "IN" else "EQUITY_US"
            values = (symbol["symbol"], symbol["name"], asset_class, symbol["exchange"].upper(), symbol["currency"], symbol["active"])
            cur.execute("""
                INSERT into instruments
                (symbol, instrument_name, asset_class, exchange, currency, tradable)
                VALUES (%s, %s, %s, %s, %s, %s)
                ON CONFLICT (symbol)
                DO UPDATE SET
                    instrument_name = EXCLUDED.instrument_name,
                    asset_class = EXCLUDED.asset_class,
                    exchange = EXCLUDED.exchange,
                    currency = EXCLUDED.currency,
                    tradable = EXCLUDED.tradable
            """, values)