package com.matheus.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Binding;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.support.converter.MessageConverter;

@Configuration
public class RabbitMqConfig {

    @Bean
    public DirectExchange exchangeNotification() {
        return new DirectExchange("notification.exchange");
    }

    // Queues

    @Bean
    public Queue notificationReceived() {
        return new Queue("notification.received.queue", true);
    }

    @Bean
    public Queue notificationFinished() {
        return new Queue("notification.finished.queue", true);
    }

    @Bean
    public Queue notificationReleased() {
        return new Queue("notification.released.queue", true);
    }

    @Bean
    public Queue notificationConsumed() {
        return new Queue("notification.consumed.queue", true);
    }

    // bindings

    @Bean
    public Binding receivedBinding() {
        return BindingBuilder.bind(notificationReceived()).to(exchangeNotification()).with("notification.received.rk");
    }

    @Bean
    public Binding finishedBinding() {
        return BindingBuilder.bind(notificationFinished()).to(exchangeNotification()).with("notification.finished.rk");
    }

    @Bean
    public Binding releasedBinding() {
        return BindingBuilder.bind(notificationReleased()).to(exchangeNotification()).with("notification.released.rk");
    }

    @Bean
    public Binding consumedBinding() {
        return BindingBuilder.bind(notificationConsumed()).to(exchangeNotification()).with("notification.consumed.rk");
    }

    @Bean
    public MessageConverter converter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        return new Jackson2JsonMessageConverter(objectMapper);
    }

}
