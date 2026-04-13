package com.capg.ApplicationService.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.MessageConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RabbitMQConfigTest {

    @Test
    void testConfigBeans() {
        RabbitMQConfig config = new RabbitMQConfig();

        TopicExchange exchange = config.exchange();
        assertEquals(RabbitMQConfig.EXCHANGE, exchange.getName());

        Queue userDeletedQueue = config.userDeletedQueue();
        assertEquals(RabbitMQConfig.USER_DELETED_QUEUE, userDeletedQueue.getName());

        Queue jobDeletedQueue = config.jobDeletedQueue();
        assertEquals(RabbitMQConfig.JOB_DELETED_QUEUE, jobDeletedQueue.getName());

        Binding userDeletedBinding = config.userDeletedBinding(userDeletedQueue, exchange);
        assertNotNull(userDeletedBinding);
        assertEquals("user.deleted", userDeletedBinding.getRoutingKey());

        Binding jobDeletedBinding = config.jobDeletedBinding(jobDeletedQueue, exchange);
        assertNotNull(jobDeletedBinding);
        assertEquals("job.deleted", jobDeletedBinding.getRoutingKey());

        MessageConverter converter = config.jsonMessageConverter();
        assertNotNull(converter);
    }
}
