package com.capg.ApplicationService.service;
import com.capg.ApplicationService.client.JobClient;
import com.capg.ApplicationService.dto.*;
import com.capg.ApplicationService.entity.Application;
import com.capg.ApplicationService.entity.ApplicationStatus;
import com.capg.ApplicationService.exception.DuplicateApplicationException;
import com.capg.ApplicationService.exception.ResourceNotFoundException;
import com.capg.ApplicationService.exception.UnauthorizedException;
import com.capg.ApplicationService.repository.ApplicationRepository;
import feign.FeignException;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ApplicationServiceImpl implements ApplicationService{

    private static final String ROLE_JOB_SEEKER = "JOB_SEEKER";
    private static final String ROLE_RECRUITER = "RECRUITER";

    private ModelMapper modelMapper;
    private ApplicationRepository repo;
    private JobClient jobClient;
    private final EventPublisher eventPublisher;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional
    @CacheEvict(
            value = {"userApplications", "jobApplicants", "adminAllApplications", "adminApplicationById"},
            allEntries = true
    )
    public ApplicationResponse apply(ApplicationRequest request,
                                     Long authenticatedUserId,
                                     String role) {
        assertRole(role, ROLE_JOB_SEEKER,
                "Only job seekers can apply for jobs");

        if(repo.existsByUserIdAndJobId(authenticatedUserId, request.getJobId())){
            throw new DuplicateApplicationException("you already applied!");
        }
        Application app = modelMapper.map(request, Application.class);
        app.setUserId(authenticatedUserId);
        app.setStatus(ApplicationStatus.APPLIED);
        app.setAppliedAt(LocalDateTime.now());
        //app.setResumeUrl(request.getResumeUrl());  // explicitly set AFTER mapping


        repo.save(app);

        ApplicationCreatedDto event =
                new ApplicationCreatedDto(
                        request.getApplicantEmail(),
                        request.getJobTitle(),
                        request.getCompany(),
                        "APPLIED"
                );

        publishAfterCommit(() -> eventPublisher.publishApplicationCreatedEvent(event));

        return modelMapper.map(app,ApplicationResponse.class);
    }

    @Override
    @Cacheable(value = "userApplications", key = "#requestedUserId + ':' + #authenticatedUserId + ':' + #role")
    public List<ApplicationResponse> getUserApplications(Long requestedUserId,
                                                         Long authenticatedUserId,
                                                         String role) {
        assertRole(role, ROLE_JOB_SEEKER,
                "Only job seekers can view applications by userId");

        if (!requestedUserId.equals(authenticatedUserId)) {
            throw new UnauthorizedException(
                    "You can only access your own applications");
        }

        return repo.findByUserId(requestedUserId)
                .stream()
                .map(app -> modelMapper.map(app, ApplicationResponse.class))
                .toList();
    }

    @Override
    @Cacheable(value = "jobApplicants", key = "#jobId + ':' + #authenticatedUserId + ':' + #role")
    public List<ApplicationResponse> getJobApplicants(Long jobId,
                                                      Long authenticatedUserId,
                                                      String role) {
        assertRole(role, ROLE_RECRUITER,
                "Only recruiters can view applicants by jobId");

        JobDetailsResponse job = fetchJob(jobId);
        if (!authenticatedUserId.equals(job.getRecruiterId())) {
            throw new UnauthorizedException(
                    "You can only access applicants for your own posted job");
        }

        return repo.findByJobId(jobId)
                .stream()
                .map(app -> modelMapper.map(app, ApplicationResponse.class))
                .toList();
    }

    @Override
    @Transactional
    @Caching(
            put = {
                    @CachePut(value = "adminApplicationById", key = "#request.applicationId + ':ADMIN'")
            },
            evict = {
                    @CacheEvict(value = {"userApplications", "jobApplicants", "adminAllApplications"}, allEntries = true)
            }
    )
    public ApplicationResponse updateStatus(StatusUpdateRequest request,
                                            Long authenticatedUserId,
                                            String role) {
        assertRole(role, ROLE_RECRUITER,
                "Only recruiters can update application status");

        Application app = repo.findById(request.getApplicationId())
                .orElseThrow(()-> new ResourceNotFoundException("Not found"));

        JobDetailsResponse job = fetchJob(app.getJobId());
        if (!authenticatedUserId.equals(job.getRecruiterId())) {
            throw new UnauthorizedException(
                    "You can only update status for applications on your own jobs");
        }

        ApplicationStatus targetStatus = ApplicationStatus.valueOf(request.getStatus());
        
        // Ensure generic updateStatus isn't used to bypass strict states
        if (targetStatus == ApplicationStatus.INTERVIEW_SCHEDULED || targetStatus == ApplicationStatus.OFFERED || targetStatus == ApplicationStatus.REJECTED) {
            throw new IllegalArgumentException("Cannot use generic update status for INTERVIEW_SCHEDULED, OFFERED, or REJECTED. Use dedicated endpoints.");
        }

        validateTransition(app.getStatus(), targetStatus);

        app.setStatus(targetStatus);
        repo.save(app);

        ApplicationStatusDto event =
                new ApplicationStatusDto(
                        app.getApplicantEmail(),
                        app.getJobTitle(),
                        request.getStatus(),
                        app.getCompany()
                );

        publishAfterCommit(() -> eventPublisher.publishApplicationStausEvent(event));

        return modelMapper.map(app, ApplicationResponse.class);
    }

    @Override
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = {"userApplications", "jobApplicants", "adminAllApplications", "adminApplicationById"}, allEntries = true)
            }
    )
    public ApplicationResponse scheduleInterview(InterviewScheduleRequest request,
                                                 Long authenticatedUserId,
                                                 String role) {
        assertRole(role, ROLE_RECRUITER, "Only recruiters can schedule interviews");

        Application app = repo.findById(request.getApplicationId())
                .orElseThrow(()-> new ResourceNotFoundException("Application not found"));

        JobDetailsResponse job = fetchJob(app.getJobId());
        if (!authenticatedUserId.equals(job.getRecruiterId())) {
            throw new UnauthorizedException("You can only schedule interviews for your own jobs");
        }

        validateTransition(app.getStatus(), ApplicationStatus.INTERVIEW_SCHEDULED);

        app.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        app.setInterviewLink(request.getInterviewLink());
        app.setInterviewDateTime(request.getInterviewDateTime());
        app.setInterviewMessage(request.getInterviewMessage());
        app.setInterviewScheduledAt(LocalDateTime.now());

        repo.save(app);

        InterviewScheduledDto event = new InterviewScheduledDto(
                app.getId(), app.getApplicantEmail(), app.getJobTitle(), app.getCompany(),
                app.getInterviewLink(), app.getInterviewDateTime(), app.getInterviewMessage(), "INTERVIEW_SCHEDULED"
        );
        publishAfterCommit(() -> eventPublisher.publishInterviewScheduledEvent(event));

        return modelMapper.map(app, ApplicationResponse.class);
    }

    @Override
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = {"userApplications", "jobApplicants", "adminAllApplications", "adminApplicationById"}, allEntries = true)
            }
    )
    public ApplicationResponse offerCandidate(Long applicationId,
                                              String offerMessage,
                                              org.springframework.web.multipart.MultipartFile offerLetterPdf,
                                              Long authenticatedUserId,
                                              String role) {
        assertRole(role, ROLE_RECRUITER, "Only recruiters can offer candidates");

        Application app = repo.findById(applicationId)
                .orElseThrow(()-> new ResourceNotFoundException("Application not found"));

        JobDetailsResponse job = fetchJob(app.getJobId());
        if (!authenticatedUserId.equals(job.getRecruiterId())) {
            throw new UnauthorizedException("You can only offer candidates for your own jobs");
        }

        validateTransition(app.getStatus(), ApplicationStatus.OFFERED);

        java.util.Map<String, String> uploadResult = cloudinaryService.uploadOfferLetter(offerLetterPdf);

        app.setStatus(ApplicationStatus.OFFERED);
        app.setOfferMessage(offerMessage);
        app.setOfferLetterUrl(uploadResult.get("url"));
        app.setOfferedAt(LocalDateTime.now());

        repo.save(app);

        OfferSentDto event = new OfferSentDto(
                app.getId(), app.getApplicantEmail(), app.getJobTitle(), app.getCompany(),
                app.getOfferLetterUrl(), app.getOfferMessage(), "OFFERED"
        );
        publishAfterCommit(() -> eventPublisher.publishOfferSentEvent(event));

        return modelMapper.map(app, ApplicationResponse.class);
    }

    @Override
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = {"userApplications", "jobApplicants", "adminAllApplications", "adminApplicationById"}, allEntries = true)
            }
    )
    public ApplicationResponse rejectCandidate(RejectCandidateRequest request,
                                               Long authenticatedUserId,
                                               String role) {
        assertRole(role, ROLE_RECRUITER, "Only recruiters can reject candidates");

        Application app = repo.findById(request.getApplicationId())
                .orElseThrow(()-> new ResourceNotFoundException("Application not found"));

        JobDetailsResponse job = fetchJob(app.getJobId());
        if (!authenticatedUserId.equals(job.getRecruiterId())) {
            throw new UnauthorizedException("You can only reject candidates for your own jobs");
        }

        validateTransition(app.getStatus(), ApplicationStatus.REJECTED);

        app.setStatus(ApplicationStatus.REJECTED);
        app.setRejectedMessage(request.getRejectionMessage());

        repo.save(app);

        ApplicationRejectedDto event = new ApplicationRejectedDto(
                app.getId(), app.getApplicantEmail(), app.getJobTitle(), app.getCompany(),
                app.getRejectedMessage(), "REJECTED"
        );
        publishAfterCommit(() -> eventPublisher.publishApplicationRejectedEvent(event));

        return modelMapper.map(app, ApplicationResponse.class);
    }

    private void validateTransition(ApplicationStatus current, ApplicationStatus target) {
        if (current == ApplicationStatus.OFFERED || current == ApplicationStatus.REJECTED) {
            throw new IllegalArgumentException("Application is in a final state (" + current + ") and cannot be updated.");
        }

        boolean isValid = false;
        switch (current) {
            case APPLIED:
                if (target == ApplicationStatus.UNDER_REVIEW || target == ApplicationStatus.REJECTED) isValid = true;
                break;
            case UNDER_REVIEW:
                if (target == ApplicationStatus.SHORTLISTED || target == ApplicationStatus.REJECTED) isValid = true;
                break;
            case SHORTLISTED:
                if (target == ApplicationStatus.INTERVIEW_SCHEDULED || target == ApplicationStatus.REJECTED) isValid = true;
                break;
            case INTERVIEW_SCHEDULED:
                if (target == ApplicationStatus.OFFERED || target == ApplicationStatus.REJECTED) isValid = true;
                break;
        }

        if (!isValid) {
            throw new IllegalArgumentException("Invalid transition from " + current + " to " + target + ". Strict workflow rules apply.");
        }
    }

    private void assertRole(String actualRole, String expectedRole, String message) {
        if (!expectedRole.equalsIgnoreCase(actualRole)) {
            throw new UnauthorizedException(message);
        }
    }

    private JobDetailsResponse fetchJob(Long jobId) {
        try {
            return jobClient.getJobById(jobId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Job not found with id: " + jobId);
        } catch (FeignException e) {
            throw new RuntimeException("Unable to validate job ownership");
        }
    }

    private void publishAfterCommit(Runnable publishAction) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            publishAction.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publishAction.run();
            }
        });
    }
}
