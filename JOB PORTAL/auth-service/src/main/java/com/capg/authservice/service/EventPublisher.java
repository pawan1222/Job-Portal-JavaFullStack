package com.capg.authservice.service;

import com.capg.authservice.dto.response.UserDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * Logic for sending messages (events) to RabbitMQ to notify other microservices.
 */
@Service
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Publishes a "User Deleted" event to the central exchange so other services can clean up their data.
     */
    public void publishUserDeletedEvent(UserDeletedEvent event) {

        rabbitTemplate.convertAndSend(
                "job-portal-exchange",
                "user.deleted",
                event
        );
    }
}