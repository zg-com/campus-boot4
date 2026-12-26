package com.etoak.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    //@Autowired
    //ChatModel chatModel;

    //注册一个ChatClient类型的对象
    @Bean
    public ChatClient chatClient(ChatModel chatModel){

        return ChatClient
                .builder(chatModel)
                .build();
    }

}
