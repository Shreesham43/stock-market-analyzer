package com.shreesha.stock_market_analyzer.config

import com.shreesha.stock_market_analyzer.graph.ParentGraph
import org.bsc.langgraph4j.studio.springboot.AbstractLangGraphStudioConfig
import org.bsc.langgraph4j.studio.springboot.LangGraphFlow
import org.springframework.context.annotation.Configuration


@Configuration
open class LangGraphConfig(
    private val parentGraph: ParentGraph
): AbstractLangGraphStudioConfig() {
    override fun getFlow(): LangGraphFlow? {
        return LangGraphFlow.builder()
            .title("LangGraph Studio")
            .stateGraph(parentGraph.buildParentGraph())
            .addInputStringArg("input")
            .build()
    }

}
