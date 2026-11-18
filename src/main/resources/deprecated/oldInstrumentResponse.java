package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AssetClassEnum;

public record oldInstrumentResponse(Long instrumentId, Long currencyId, String symbol, AssetClassEnum assetClass) {}
