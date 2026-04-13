package com.capg.NotificationService.consumer;

import com.capg.NotificationService.dto.ApplicationCreatedDto;
import com.capg.NotificationService.dto.ApplicationStatusDto;
import com.capg.NotificationService.dto.JobCreatedDto;
import com.capg.NotificationService.service.EmailService;
import com.capg.NotificationService.service.EmailTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailService emailService;
    private final EmailTemplateService templateService;

    @RabbitListener(queues = "notification.application.created.queue")
    public void handleApplicationCreated(ApplicationCreatedDto event) {
        log.info("Handling ApplicationCreated for : {}", event.getApplicantEmail());
        String msg = "Thank you for applying. We have successfully received your application for the " 
                   + event.getJobTitle() + " position at " + event.getCompany() + ".";
        
        String htmlBody = templateService.buildGenericEmail("Application Received", msg);
        
        emailService.sendEmail(
                event.getApplicantEmail(),
                "Application Received - " + event.getJobTitle(),
                htmlBody
        );
    }

    @RabbitListener(queues = "notification.application.status.queue")
    public void handleApplicationStatus(ApplicationStatusDto event) {
        log.info("Handling ApplicationStatus Update for : {} to {}", event.getUserEmail(), event.getStatus());
        String msg = "Your application for " + event.getJobTitle() + " at " + event.getCompany()
                   + " status has been updated to: " + event.getStatus();
                   
        String htmlBody = templateService.buildGenericEmail("Status Update", msg);
        
        emailService.sendEmail(
                event.getUserEmail(),
                "Application Status Update",
                htmlBody
        );
    }

    @RabbitListener(queues = "notification.job.created.queue")
    public void handleJobCreated(JobCreatedDto event) {
        log.info("Handling JobCreated forTitle: {}", event.getJobTitle());
        String msg = "Your job '" + event.getJobTitle() + "' is now live on the portal.";
        
        String htmlBody = templateService.buildGenericEmail("Job Posted Successfully", msg);
        
        emailService.sendEmail(
                event.getRecruiterEmail(),
                "Job Posted: " + event.getJobTitle(),
                htmlBody
        );
    }

    @RabbitListener(queues = "notification.interview.scheduled.queue")
    public void handleInterviewScheduled(com.capg.NotificationService.dto.InterviewScheduledDto event) {
        log.info("Handling InterviewScheduled for: {}", event.getApplicantEmail());
        String body = "Congratulations! You have been shortlisted for the role of " 
                    + event.getJobTitle() + " at " + event.getCompany() + ".\n\n" 
                    + "Your interview is scheduled for: " + event.getInterviewDateTime() + "\n" 
                    + "Message from Recruiter: " + event.getInterviewMessage() + "\n\n" 
                    + "Best of luck!\n" + event.getCompany() + " Hiring Team";

        String htmlBody = templateService.buildGenericEmail(
                "Interview Scheduled", 
                body, 
                "Join Interview", 
                event.getInterviewLink());

        emailService.sendEmail(
                event.getApplicantEmail(),
                "Interview Scheduled: " + event.getJobTitle() + " at " + event.getCompany(),
                htmlBody
        );
    }

    @RabbitListener(queues = "notification.offer.sent.queue")
    public void handleOfferSent(com.capg.NotificationService.dto.OfferSentDto event) {
        log.info("Handling OfferSent for: {}", event.getApplicantEmail());
        String body = "Congratulations! We are thrilled to offer you the position of " 
                    + event.getJobTitle() + " at " + event.getCompany() + ".\n\n" 
                    + "Message from Recruiter: " + event.getOfferMessage() + "\n\n" 
                    + "We look forward to welcoming you to the team!\n\n" 
                    + "Sincerely,\n" + event.getCompany() + " Hiring Team";

        String htmlBody = templateService.buildGenericEmail(
                "Job Offer", 
                body, 
                "View Offer Letter", 
                event.getOfferLetterUrl());

        emailService.sendEmail(
                event.getApplicantEmail(),
                "Job Offer: " + event.getJobTitle() + " at " + event.getCompany(),
                htmlBody
        );
    }

    @RabbitListener(queues = "notification.application.rejected.queue")
    public void handleApplicationRejected(com.capg.NotificationService.dto.ApplicationRejectedDto event) {
        log.info("Handling ApplicationRejection for: {}", event.getApplicantEmail());
        String body = "Thank you for taking the time to apply for the " + event.getJobTitle() + " role at " + event.getCompany() + ".\n\n" 
                    + "Message from Recruiter: " + event.getRejectionMessage() + "\n\n" 
                    + "While we will not be moving forward with your application at this time, we encourage you to apply for future openings.\n\n" 
                    + "Best regards,\n" + event.getCompany() + " Hiring Team";

        String htmlBody = templateService.buildGenericEmail("Application Update", body);

        emailService.sendEmail(
                event.getApplicantEmail(),
                "Update regarding your application for " + event.getJobTitle() + " at " + event.getCompany(),
                htmlBody
        );
    }
}