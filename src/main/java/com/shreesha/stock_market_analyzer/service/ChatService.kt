package com.shreesha.stock_market_analyzer.service

import com.shreesha.stock_market_analyzer.graph.ParentGraph
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import kotlin.jvm.optionals.getOrNull


@Service
class ChatService(
    private val parentGraph: ParentGraph
) {
    companion object {
        private val log = LoggerFactory.getLogger(ChatService::class.java)
    }
    fun chat(query: String): String{
        log.info("Started Processing")
        val chatState = parentGraph
            .buildParentGraph()
            .compile()
            .invoke(mapOf("userQuery" to query))
            .getOrNull()

        if(chatState != null){
            log.info(chatState.summary)
            return chatState.summary
        }
         return "Something went wrong"
    }
}