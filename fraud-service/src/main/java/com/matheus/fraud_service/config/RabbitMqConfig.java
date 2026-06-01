package com.matheus.fraud_service.config;

import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Binding;

@Configuration
public class RabbitMqConfig {

    // consumer
    @Bean
    public Queue creditQueue() {
        return new Queue("credit.queue", true);
    }

    @Bean
    public Binding creditBinding() {
        return BindingBuilder.bind(creditQueue()).to(exchange()).with("credit.routingKey");
    }


    @Bean
    public DirectExchange exchange() {
        return new DirectExchange("credit.analysis");
    }

    // producer
    @Bean
    public DirectExchange resultExchange() {
        return new DirectExchange("fraud.result.exchange");
    }


    //converter

    @Bean
    public MessageConverter converter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
