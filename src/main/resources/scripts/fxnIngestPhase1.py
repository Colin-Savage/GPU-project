import json
import time

import requests

import os
from pathlib import Path
from dotenv import load_dotenv

SCRIPT_DIR = Path(__file__).resolve().parent
# .env lives at the project root (scripts -> resources -> main -> src -> root)
load_dotenv(SCRIPT_DIR.parents[3] / ".env")

api_key = os.getenv("spring.datasource.fauxnanceKey") or os.getenv("FAUXNANCE_KEY")
if not api_key:
    raise SystemExit("API key not found in .env")

cursor = None
allSymbols = []

start = time.perf_counter()
i = 1
while True:
    response = requests.get("https://api.fauxnance.neueda.com/v1/symbols",
                            headers={"X-Api-Key": api_key, "Accept": "application/json"},
                            params={"cursor": cursor})

    if response.status_code != 200:
        with open(SCRIPT_DIR / "errors.json", "a") as f:
            f.write(response.text + "\n")
        print(f"ERROR {response.status_code}: {response.text[:300]}")
        break

    data = response.json()

    allSymbols.extend(data["data"]["symbols"])

    with open(SCRIPT_DIR / "symbols.json", "w") as f:
        json.dump(allSymbols,f, indent=2, sort_keys=True)

    print(f"{i} done. {time.perf_counter() - start}s elapsed. Source: {data['meta']['source']}")
    i += 1

    cursor = data["data"]["cursor"]
    if cursor is None:
        break