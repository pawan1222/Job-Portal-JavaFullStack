package com.capg.authservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RabbitMQConfigTest {

    private final RabbitMQConfig rabbitMQConfig = new RabbitMQConfig();

    @Test
    void exchange_isConfiguredCorrectly() {
        TopicExchange exchange = rabbitMQConfig.exchange();
        assertNotNull(exchange);
        assertEquals("job-portal-exchange", exchange.getName());
    }

    @Test
    void jsonMessageConverter_isConfiguredCorrectly() {
        MessageConverter converter = rabbitMQConfig.jsonMessageConverter();
        assertNotNull(converter);
        assertTrue(converter instanceof Jackson2JsonMessageConverter);
    }
}
