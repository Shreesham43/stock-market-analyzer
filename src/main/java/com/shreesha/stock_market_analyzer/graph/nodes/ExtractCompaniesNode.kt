package com.shreesha.stock_market_analyzer.graph.nodes

import com.shreesha.stock_market_analyzer.graph.ChatState
import org.bsc.langgraph4j.action.AsyncNodeAction
import org.slf4j.LoggerFactory
import org.springframework.ai.chat.client.ChatClient
import org.springframework.core.ParameterizedTypeReference
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

@Component
class ExtractCompaniesNode(
    private val chatClient: ChatClient
): AsyncNodeAction<ChatState> {
    companion object {
        private val log = LoggerFactory.getLogger(ExtractCompaniesNode::class.java)
    }
    override fun apply(state: ChatState): CompletableFuture<Map<String?, Any?>?>? {
        val system = """
            You extract company names from a user query.
            Return ONLY a JSON array of company names. No extra text.
            Examples:
            Input: "Get me stock price for apple" -> ["Apple"]
            Input: "Show prices for Apple and Microsoft" -> ["Apple", "Microsoft"]
        """.trimIndent()

        return CompletableFuture.supplyAsync{
            val companies = chatClient.prompt()
                .system(system)
                .user(state.userQuery)
                .call()
                .entity(object : ParameterizedTypeReference<List<String>>() {})?.toList() ?: emptyList()
        companies.forEach { log.info(it) }
            mapOf("companies" to companies)
        }
    }
}