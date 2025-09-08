package com.shreesha.stock_market_analyzer.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
open class RestClientConfig(
    @Value("\${tiingo.base-url}")
    private val baseUrl: String
) {

    @Bean("TiingoClient")
    open fun restClient(): RestClient =
        RestClient.builder()
            .baseUrl(baseUrl)
            .build()
}