package com.shreesha.stock_market_analyzer.graph.nodes

import com.shreesha.stock_market_analyzer.graph.ChatState
import org.bsc.langgraph4j.action.AsyncNodeAction
import org.springframework.ai.chat.client.ChatClient
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

@Component
class PriceFormatterNode(
    private val chatClient: ChatClient
): AsyncNodeAction<ChatState> {
    override fun apply(state: ChatState): CompletableFuture<Map<String?, Any?>?>? {
        val systemPrompt = """
        You are a stock analysis assistant.

        Input:
        - User query: "${state.userQuery}"
        - Companies: ${state.companies()}
        - Stock symbols and quotes: ${state.quotes()}

        Instructions:
        1. Identify which stock is most relevant to the user's query.
        2. State its current price clearly.
        3. Then, list the other stocks and their prices.
        4. Respond only in plain text, no JSON or extra commentary.
        5. Be concise but clear.
        
        Example format:

        "The most relevant stock for your query '{userQuery}' is Apple (AAPL) at $123.45. 
        Other matching stocks: Microsoft (MSFT) $234.56, Google (GOOGL) $345.67."
    """.trimIndent()

        return CompletableFuture.supplyAsync{
            val response = chatClient.prompt()
                .system(systemPrompt)
                .call()
                .entity(String::class.java) ?: "No response"

            mapOf("summary" to response)
        }
    }
}