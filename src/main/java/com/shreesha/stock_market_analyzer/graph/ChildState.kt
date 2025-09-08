package com.shreesha.stock_market_analyzer.graph

import com.shreesha.stock_market_analyzer.domain.LastPrice
import org.bsc.langgraph4j.state.AgentState

data class ChildState(
    val symbol: String,
    var quote: LastPrice? = null,
    val init: Map<String, Any> = emptyMap()
): AgentState(init)
