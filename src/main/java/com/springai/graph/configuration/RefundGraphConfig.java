package com.springai.graph.configuration;

import com.springai.graph.dto.RefundModels.*;
import com.springai.graph.service.RefundService;
import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RefundGraphConfig {

    @Bean
    Agent<String, Reply> refundAgent (
            ChatModel chatModel,
            RefundService refundService) {

        //Node 1: Extract OrderID using LLM
        var extract = AgentNodes.subgraph(
                "extract",
                ToolCallLoop.builder()
                        .inputType(String.class)
                        .outputType(Details.class)
                        .build()
                );

        // Node 2: Retrieve order information
        var lookup = Node.builder("lookup")
                .inputType(Details.class)
                .outputType(Order.class)
                .action(refundService::findOrder)
                .build();

        // Node 3: Eligible refund
        var accept = Node.builder("accept")
                .inputType(Order.class)
                .outputType(Reply.class)
                .action(refundService::accept)
                .build();

        // Node 4: Explain the decision
        var explain = Node.builder("explain")
                .inputType(Order.class)
                .outputType(Reply.class)
                .action(refundService::explain)
                .build();

        // Connect the nodes
        var graph = Graph.builder()
                .inputType(String.class)
                .outputType(Reply.class)
                .build(g -> g
                        .edge(g.start, extract)
                        .edge(extract, lookup)

                        .conditionalEdge(
                                lookup,
                                accept,
                                refundService::isEligible
                        )

                        .conditionalEdge(
                                lookup,
                                explain,
                                order -> !refundService.isEligible(order)
                        )

                        .edge(accept, g.end)
                        .edge(explain, g.end)
                );

        // Create the agent

        return ModelGraphAgent.builder(graph, chatModel)
                .instructions("""
                    Extract a single order ID from the customer request.
                    If the order ID is missing or ambiguous,
                    return an empty orderId.
                    Never invent an order ID.
                    Do not decide refund eligibility.
                    """)
                .build();
        }
}
