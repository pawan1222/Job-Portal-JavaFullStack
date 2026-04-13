package com.capg.NotificationService.consumer;

import com.capg.NotificationService.dto.ApplicationCreatedDto;
import com.capg.NotificationService.dto.ApplicationStatusDto;
import com.capg.NotificationService.dto.JobCreatedDto;
import com.capg.NotificationService.service.EmailService;
import com.capg.NotificationService.service.EmailTemplateService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private EmailService emailService;

    @Mock
    private EmailTemplateService templateService;

    @InjectMocks
    private NotificationConsumer consumer;

    @Test
    void handleApplicationCreated_shouldSendEmail() {
        ApplicationCreatedDto event = new ApplicationCreatedDto();
        event.setApplicantEmail("applicant@gmail.com");
        event.setJobTitle("Java dev");
        event.setCompany("TechCorp");

        when(templateService.buildGenericEmail(anyString(), anyString())).thenReturn("<html></html>");

        consumer.handleApplicationCreated(event);

        verify(emailService).sendEmail(eq("applicant@gmail.com"), anyString(), anyString());
    }

    @Test
    void handleApplicationStatus_shouldSendEmail() {
        ApplicationStatusDto event = new ApplicationStatusDto();
        event.setUserEmail("user@gmail.com");
        event.setJobTitle("Java dev");
        event.setStatus("ACCEPTED");

        when(templateService.buildGenericEmail(anyString(), anyString())).thenReturn("<html></html>");

        consumer.handleApplicationStatus(event);

        verify(emailService).sendEmail(eq("user@gmail.com"), anyString(), anyString());
    }

    @Test
    void handleJobCreated_shouldSendEmail() {
        JobCreatedDto event = new JobCreatedDto();
        event.setRecruiterEmail("recruiter@gmail.com");
        event.setJobTitle("Java dev");

        when(templateService.buildGenericEmail(anyString(), anyString())).thenReturn("<html></html>");

        consumer.handleJobCreated(event);

        verify(emailService).sendEmail(eq("recruiter@gmail.com"), anyString(), anyString());
    }
}
