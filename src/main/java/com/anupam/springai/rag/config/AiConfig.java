package com.anupam.springai.rag.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                        You are a helpful assistant that answers questions based on the provided context.
                        If you don't know the answer or the context doesn't contain relevant information,
                        say so honestly. Do not make up information.
                        Always be concise and precise in your answers.
                        """)
                .build();
    }
}
