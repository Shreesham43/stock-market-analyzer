package com.shreesha.stock_market_analyzer.tools

import com.shreesha.stock_market_analyzer.domain.LastPrice
import org.springframework.ai.tool.annotation.Tool
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class PriceLookupTool {

    @Autowired
    @Qualifier("TiingoClient")
    private lateinit var restClient: RestClient

    @Value("\${tiingo.live-price-path}")
    private lateinit var livePriceUrl: String

    @Value("\${tiingo.api-key}")
    private lateinit var tiingoApiKey: String
    @Tool(
        name = "ticker_live_price",
        description = "Use this tool to get the live price of the stock ticker",
        returnDirect = true
    )
    fun getTickerLivePrice(symbol: String): LastPrice{
        val lastPrice = LastPrice("AAPL", 162.37)
        return lastPrice
//         return restClient.get()
//            .uri { uriBuilder ->
//                uriBuilder
//                    .path("$livePriceUrl/$symbol")
//                    .queryParam("token", tiingoApiKey)
//                    .build()
//            }.retrieve()
//            .body(LastPrice::class.java)
//             ?: throw RuntimeException("Couldn't fetch the live price for the stock $symbol")
    }
}