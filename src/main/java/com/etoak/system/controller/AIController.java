package com.etoak.system.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    ChatModel chatModel;

    @GetMapping("/test01")
    public String test01(@RequestParam(defaultValue = "你是谁?") String msg){
        return chatModel.call(msg);
    }

    @GetMapping("/test02")
    public Flux<String> test02(@RequestParam(defaultValue = "你是谁?") String msg){
        return chatModel.stream(msg);
    }

}
