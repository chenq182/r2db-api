package com.riskbird.r2db_api.controller;

import com.riskbird.r2db_api.service.DemoService;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import reactor.core.publisher.Mono;

@Controller
public class StatusController {
    @Autowired
    private DemoService demoService;

    @WithSpan
    @ResponseBody
    @RequestMapping("/start")
    public Mono<String> start(){
        return demoService.demo("start");
    }

    @WithSpan
    @ResponseBody
    @RequestMapping("/ready")
    public Mono<String> ready(){
        return demoService.demo("ready");
    }

    @WithSpan
    @ResponseBody
    @RequestMapping("/alive")
    public Mono<String> alive(){
        return demoService.demo("alive");
    }
}
