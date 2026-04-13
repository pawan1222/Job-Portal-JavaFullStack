package com.capg.ApplicationService.service;

import com.capg.ApplicationService.dto.ApplicationCreatedDto;
import com.capg.ApplicationService.dto.ApplicationStatusDto;
import com.capg.ApplicationService.dto.StatusUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishApplicationCreatedEvent(
            ApplicationCreatedDto event) {

        rabbitTemplate.convertAndSend(
                "job-portal-exchange",
                "notification.application.created",
                event
        );
    }
    public void publishApplicationStausEvent(
            ApplicationStatusDto event) {

        rabbitTemplate.convertAndSend(
                "job-portal-exchange",
                "notification.application.status",
                event
        );
    }

    public void publishInterviewScheduledEvent(com.capg.ApplicationService.dto.InterviewScheduledDto event) {
        rabbitTemplate.convertAndSend(
                "job-portal-exchange",
                "notification.interview.scheduled",
                event
        );
    }

    public void publishOfferSentEvent(com.capg.ApplicationService.dto.OfferSentDto event) {
        rabbitTemplate.convertAndSend(
                "job-portal-exchange",
                "notification.offer.sent",
                event
        );
    }

    public void publishApplicationRejectedEvent(com.capg.ApplicationService.dto.ApplicationRejectedDto event) {
        rabbitTemplate.convertAndSend(
                "job-portal-exchange",
                "notification.application.rejected",
                event
        );
    }
}
