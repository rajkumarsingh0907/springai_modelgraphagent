package com.springai.graph.controller;

import com.springai.graph.dto.RefundModels.*;
import org.springframework.ai.agent.Agent;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RefundController {

    private final Agent<String,Reply> agent;

    public RefundController(
            @Qualifier("refundAgent")
            Agent<String, Reply> agent) {

        this.agent = agent;
    }

    @PostMapping("/api/agent/refund")
    public Reply refund(@RequestBody Request request) {

        return agent.result(request.message()).output();
    }
}
