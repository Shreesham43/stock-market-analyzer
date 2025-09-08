package com.shreesha.stock_market_analyzer.graph

import com.shreesha.stock_market_analyzer.graph.nodes.FetchPricesNode
import org.bsc.langgraph4j.StateGraph
import org.bsc.langgraph4j.state.AgentStateFactory
import org.springframework.stereotype.Component

@Component
class ChildGraph(
    private val fetchPricesNode: FetchPricesNode
) {

    object ChildStateFactory : AgentStateFactory<ChildState> {
        override fun apply(initData: Map<String, Any>): ChildState {
            return ChildState(
                symbol = initData["symbol"].toString(),
                init = initData,
            )
        }
    }

    fun buildChildGraph(): StateGraph<ChildState> {
        val childGraph = StateGraph(ChildStateFactory)
        childGraph.addNode("fetch_price", fetchPricesNode)
        childGraph.addEdge(StateGraph.START, "fetch_price")
        childGraph.addEdge("fetch_price", StateGraph.END)
        return childGraph
    }
}