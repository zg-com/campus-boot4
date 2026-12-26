package com.etoak.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    @Bean
    public ChatClient chatClient(ChatModel chatModel, VectorStore vectorStore) {
        // 1. 构建 RAG 检索增强拦截器
        RetrievalAugmentationAdvisor ragAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .similarityThreshold(0.5) // 相似度阈值（0~1），过滤掉不相关的文档片段
                        .topK(3)                  // 每次最多取最相关的 3 个切片喂给大模型
                        .build())
                .build();

        // 2. 构建带默认人设和 RAG 能力的 ChatClient
        return ChatClient.builder(chatModel)
                .defaultSystem("你是智能校园助理，专门为学生和老师提供帮助。请优先根据检索到的知识库资料准确、简洁地回答问题；如果知识库中没有相关资料，请结合常识友好解答，并如实说明知识库中暂未收录该信息。")
                .defaultAdvisors(ragAdvisor)
                .build();
    }
}
