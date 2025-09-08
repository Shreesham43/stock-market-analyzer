package com.shreesha.stock_market_analyzer.domain

data class SymbolDetail(
    var ticker: String,
    var assetType: String,
    var countryCode: String,
    var isActive: Boolean,
    var name: String
)