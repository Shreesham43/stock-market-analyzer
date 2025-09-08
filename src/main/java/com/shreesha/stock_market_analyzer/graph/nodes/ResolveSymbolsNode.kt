package com.shreesha.stock_market_analyzer.graph.nodes

import com.shreesha.stock_market_analyzer.domain.SymbolDetail
import com.shreesha.stock_market_analyzer.graph.ChatState
import com.shreesha.stock_market_analyzer.tools.SymbolLookupTool
import org.bsc.langgraph4j.action.AsyncNodeAction
import org.slf4j.LoggerFactory
import org.springframework.ai.chat.client.ChatClient
import org.springframework.core.ParameterizedTypeReference
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture


@Component
class ResolveSymbolsNode(
    private val chatClient: ChatClient,
    private val symbolTool: SymbolLookupTool
): AsyncNodeAction<ChatState> {
    companion object {
        private val log = LoggerFactory.getLogger(ResolveSymbolsNode::class.java)
    }
    override fun apply(state: ChatState): CompletableFuture<Map<String, Any>> {
        log.info("in Resolving")
        val system = """
            You are a symbol resolver.

For each company in the user query:
1. Call the tool symbolLookup(companyName).
2. From the tool’s response, choose the most likely equity symbol 
   (prefer US common stock if multiple exist).
3. Construct a JSON array of objects with the following structure:

[
  {
    "ticker": "AAPL",
    "assetType": "Equity",
    "countryCode": "US",
    "isActive": true,
    "name": "Apple Inc."
  },
  {
    "ticker": "MSFT",
    "assetType": "Equity",
    "countryCode": "US",
    "isActive": true,
    "name": "Microsoft Corporation"
  }
]

Rules:
- Return ONLY a valid JSON array of objects in the above format.
- Do not include extra commentary or text.
- Ensure that the JSON keys exactly match: ticker, assetType, countryCode, isActive, name.
        """.trimIndent()

        val companiesList = state.companies().joinToString(prefix = "[", postfix = "]") { "\"$it\"" }

        return CompletableFuture.supplyAsync{
            val symbolDetails = chatClient.prompt()
                .system(system)
                .tools(symbolTool)
                .user("Companies: $companiesList")
                .call()
                .entity(object : ParameterizedTypeReference<List<SymbolDetail>>() {}) ?: emptyList()
        symbolDetails.forEach { log.info(it.ticker) }
            mapOf(Pair("symbols", symbolDetails))
        }
    }
}