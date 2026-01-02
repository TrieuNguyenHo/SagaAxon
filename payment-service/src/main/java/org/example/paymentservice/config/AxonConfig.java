package org.example.paymentservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AxonConfig {
    @Bean
    @Primary
    public Serializer jacksonSerializer(ObjectMapper objectMapper) {
        // ObjectMapper này thường được Spring Boot tạo sẵn nếu có starter-web
        return JacksonSerializer.builder()
                .objectMapper(objectMapper)
                .defaultTyping() // Quan trọng để Axon biết class nào khi deserialize
                .build();
    }
}