package com.shreesha.stock_market_analyzer.graph

import com.shreesha.stock_market_analyzer.domain.SymbolDetail
import org.bsc.langgraph4j.state.AgentState

data class ChatState(
    var userQuery: String,
    var summary: String = "",
    var init: Map<String, Any> = emptyMap()
) : AgentState(init) {
    fun companies(): List<String> = value<List<String>>("companies").orElse(emptyList())
    fun symbols(): List<SymbolDetail> = value<List<SymbolDetail>>("symbols").orElse(emptyList())
    fun quotes(): List<ChildState> = value<List<ChildState>>("quotes").orElse(emptyList())
}