package com.neueda.leap.src.DTOs;

import com.neueda.leap.src.Enums.AssetClassEnum;

public record InstrumentResponse(Long instrumentId, Long currencyId, String symbol, AssetClassEnum assetClass) {}
