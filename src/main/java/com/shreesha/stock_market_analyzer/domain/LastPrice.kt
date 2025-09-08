package com.shreesha.stock_market_analyzer.domain

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class LastPrice(
    var ticker: String,
    var price: Double
)