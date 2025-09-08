package com.shreesha.stock_market_analyzer.graph

import com.shreesha.stock_market_analyzer.domain.SymbolDetail
import com.shreesha.stock_market_analyzer.graph.nodes.ExtractCompaniesNode
import com.shreesha.stock_market_analyzer.graph.nodes.PriceFormatterNode
import com.shreesha.stock_market_analyzer.graph.nodes.ResolveSymbolsNode
import com.shreesha.stock_market_analyzer.graph.nodes.RunChildGraphsNode
import org.bsc.langgraph4j.StateGraph
import org.bsc.langgraph4j.state.AgentStateFactory
import org.bsc.langgraph4j.state.Channels
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

@Component
class ParentGraph(
    private val extractCompaniesNode: ExtractCompaniesNode,
    private val resolveSymbolsNode: ResolveSymbolsNode,
    private val runChildGraphsNode: RunChildGraphsNode,
    private val priceFormatterNode: PriceFormatterNode
) {
    object ChatStateFactory : AgentStateFactory<ChatState> {
        override fun apply(initData: Map<String, Any>): ChatState {
            return ChatState(
                userQuery = initData["userQuery"].toString(),
                init = initData,
            )
        }
    }

    fun buildParentGraph(): StateGraph<ChatState> {
        val parentGraph = StateGraph(
            mapOf(
                "companies" to Channels.appender { mutableListOf<String>() },
                "symbols" to Channels.appender { mutableListOf<SymbolDetail>() },
                "quotes" to Channels.appender { mutableListOf<ChildState>() }
            ),
            ChatStateFactory
        )
        parentGraph.addNode("extract_companies", extractCompaniesNode)
        parentGraph.addNode("resolve_symbols", resolveSymbolsNode)
        parentGraph.addNode("run_child_graphs", runChildGraphsNode)
        parentGraph.addNode("price_formatter", priceFormatterNode)
        parentGraph.addEdge(StateGraph.START, "extract_companies")
        parentGraph.addConditionalEdges(
            "extract_companies",
            {
                    state: ChatState ->
                CompletableFuture.supplyAsync { if(state.companies().isNotEmpty()) "resolve_symbols" else StateGraph.END }
            },
            mapOf(
                "resolve_symbols" to "resolve_symbols",
                StateGraph.END to StateGraph.END
            )
        )
        parentGraph.addConditionalEdges(
            "resolve_symbols",
            { state: ChatState ->
                 CompletableFuture.supplyAsync { if (state.symbols().isNotEmpty()) "run_child_graphs" else StateGraph.END}
            },
            mapOf(
                "run_child_graphs" to "run_child_graphs",
                StateGraph.END to StateGraph.END
            )

        )
        parentGraph.addEdge("run_child_graphs", "price_formatter")
        parentGraph.addEdge("price_formatter", StateGraph.END)

        return parentGraph

    }
}