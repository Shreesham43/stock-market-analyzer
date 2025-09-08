package com.shreesha.stock_market_analyzer.controller

import com.shreesha.stock_market_analyzer.service.ChatService
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class ChatController(
    private val chatService: ChatService
) {
    companion object {
        private val log = LoggerFactory.getLogger(ChatController::class.java)
    }
    @GetMapping("/chat")
    fun chat(@RequestParam("query") query: String): String {
        log.info("Processing request")
        return chatService.chat(query)
    }
}