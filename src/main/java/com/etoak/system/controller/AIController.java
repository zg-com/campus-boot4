package com.etoak.system.controller;

import com.etoak.system.service.ChatHistoryService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ChatHistoryService chatHistoryService;

    @GetMapping(value = "/chat", produces = "text/plain;charset=UTF-8")
    public Flux<String> chat(
            @RequestParam(defaultValue = "你是谁?") String msg,
            @RequestParam(required = false) Long sessionId) {

        // 游客模式（未登录，无 sessionId）：直接走 RAG 对话，不入库
        if (sessionId == null) {
            return chatClient.prompt().user(msg).stream().content();
        }

        // 1. 先查出最近 10 条历史记录（5 轮上下文）
        List<Message> history = chatHistoryService.getRecentAiMessages(sessionId, 10);

        // 2. 把用户这一句提问存入数据库
        chatHistoryService.saveMessage(sessionId, "user", msg);

        // 3. 边流式输出给前端，边用 StringBuilder 收集完整回复，结束后存入数据库
        StringBuilder fullReply = new StringBuilder();
        return chatClient.prompt()
                .messages(history)
                .user(msg)
                .stream()
                .content()
                .doOnNext(fullReply::append)
                .doOnComplete(() -> {
                    if (!fullReply.isEmpty()) {
                        chatHistoryService.saveMessage(sessionId, "ai", fullReply.toString());
                    }
                });
    }
}
