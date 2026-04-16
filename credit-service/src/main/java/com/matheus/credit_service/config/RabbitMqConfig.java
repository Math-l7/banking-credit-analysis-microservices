package com.matheus.credit_service.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Binding;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.support.converter.MessageConverter;

@Configuration
public class RabbitMqConfig {

    // producer to credit
    @Bean
    public DirectExchange exchangeCredit() {
        return new DirectExchange("credit.analysis");
    }

    // producer to Notification

    @Bean
    public DirectExchange exchangeNotification() {
        return new DirectExchange("notification.exchange");
    }

    // consumer
    @Bean
    public DirectExchange resultExchange() {
        return new DirectExchange("fraud.result.exchange");
    }

    @Bean
    public Queue resultQueue() {
        return new Queue("fraud.result.queue", true);
    }

    @Bean
    public Binding resultBinding() {
        return BindingBuilder.bind(resultQueue()).to(resultExchange()).with("fraud.result.rk");
    }

    // converter

    @Bean
    public MessageConverter converter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        return new Jackson2JsonMessageConverter(objectMapper);
    }

}
