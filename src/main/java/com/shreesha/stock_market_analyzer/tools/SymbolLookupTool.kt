package com.shreesha.stock_market_analyzer.tools

import com.shreesha.stock_market_analyzer.domain.SymbolDetail
import org.springframework.ai.tool.annotation.Tool
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class SymbolLookupTool {

    @Autowired
    @Qualifier("TiingoClient")
    private lateinit var restClient: RestClient

    @Value("\${tiingo.search-name-path}")
    private lateinit var searchNameUrl: String

    @Value("\${tiingo.api-key}")
    private lateinit var tiingoApiKey: String

    @Tool(
        description = "Given a company name, return up to 5 matching stock symbols with metadata.",
    )
    fun symbolLookup(companyName: String): List<SymbolDetail> {
        val ticker1 = SymbolDetail(
            "AAPL",
            "Stock",
            "US",
            true,
            "Apple Inc"
        )

        val ticker2 = SymbolDetail(
            "PNPL",
            "Stock",
            "US",
            true,
            "Pineapple Exprss"
        )

        return listOf(ticker1, ticker2)
//        return restClient.get()
//            .uri{uriBuilder ->
//                uriBuilder
//                    .path(searchNameUrl)
//                    .queryParam("query", companyName)
//                    .queryParam("token", tiingoApiKey)
//                    .build()
//            }
//            .retrieve()
//            .body(Array<TickerDetail>::class.java)
//            ?. let { ArrayList(it.toList()) }
//            ?: ArrayList()

    }
}