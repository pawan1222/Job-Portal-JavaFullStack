package com.capg.authservice.config;


import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures RabbitMQ for inter-service communication.
 */
@Configuration
public class RabbitMQConfig {

    // The central exchange for all job-portal messages
    public static final String EXCHANGE = "job-portal-exchange";

    /**
     * Defines the Topic Exchange where messages are sent.
     */
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    /**
     * Configures the message converter to use JSON format for all RabbitMQ messages.
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
