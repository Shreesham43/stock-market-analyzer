package com.shreesha.stock_market_analyzer.config

import org.springframework.ai.chat.client.ChatClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
open class ChatClientConfig(
    private val builder: ChatClient.Builder
) {

    @Bean
    open fun chatClient(): ChatClient {
        return builder.build()
    }
}