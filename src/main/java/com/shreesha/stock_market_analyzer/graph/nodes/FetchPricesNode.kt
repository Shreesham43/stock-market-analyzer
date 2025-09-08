package com.shreesha.stock_market_analyzer.graph.nodes

import com.shreesha.stock_market_analyzer.domain.LastPrice
import com.shreesha.stock_market_analyzer.graph.ChildState
import com.shreesha.stock_market_analyzer.tools.PriceLookupTool
import org.bsc.langgraph4j.action.AsyncNodeAction
import org.springframework.ai.chat.client.ChatClient
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

@Component
class FetchPricesNode(
    private val chatClient: ChatClient,
    private val priceTool: PriceLookupTool
): AsyncNodeAction<ChildState> {

    override fun apply(state: ChildState): CompletableFuture<Map<String?, Any?>?> {
        val system = """
            You are a price fetcher.

For each stock symbol in the list:
1. Call the tool getPrice(symbol).
2. From the tool’s response, extract the most recent price.

Return ONLY a JSON array of objects in the following format:
[
  {
    "ticker": "AAPL",
    "last": 123.45
  },
  {
    "ticker": "MSFT",
    "last": 345.67
  }
]

Rules:
- The field names must be exactly: ticker, last.
- Do not include any extra text or commentary.
- Ensure the JSON is a valid array of LastPrice objects.
        """.trimIndent()

        return CompletableFuture.supplyAsync{
            val lastPrice = chatClient.prompt()
                .system(system)
                .tools(priceTool)
                .user("Symbols: ${state.symbol}")
                .call()
                .entity(LastPrice::class.java)
                ?: throw RuntimeException("Could not fetch price for symbol ${state.symbol}")

            mapOf(Pair("quote", lastPrice))
        }




    }
}