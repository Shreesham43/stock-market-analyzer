package com.shreesha.stock_market_analyzer.graph.nodes

import com.shreesha.stock_market_analyzer.graph.ChatState
import com.shreesha.stock_market_analyzer.graph.ChildGraph
import org.bsc.langgraph4j.action.AsyncNodeAction
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture

@Component
class RunChildGraphsNode(
    private val childGraph: ChildGraph
): AsyncNodeAction<ChatState> {
    override fun apply(state: ChatState): CompletableFuture<Map<String?, Any?>?> {
        // Return needs to be CompletableFuture. Need to find a way to use coroutines
        val futures = state.symbols().map { symbol ->
            CompletableFuture.supplyAsync {
                childGraph.buildChildGraph().compile().invoke(mapOf("symbol" to symbol))
            }
        }
        return CompletableFuture.allOf(*futures.toTypedArray())
            .thenApply {
                val childStates = futures.mapNotNull { f ->
                    val opt = f.join()
                    if (opt.isPresent) opt.get() else null
                }
                mapOf("quotes" to childStates)
            }
    }
}