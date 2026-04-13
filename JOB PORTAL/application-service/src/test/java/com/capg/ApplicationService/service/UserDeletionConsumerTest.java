package com.capg.ApplicationService.service;

import com.capg.ApplicationService.dto.UserDeletedEvent;
import com.capg.ApplicationService.entity.Application;
import com.capg.ApplicationService.repository.ApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDeletionConsumerTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @InjectMocks
    private UserDeletionConsumer consumer;

    @Test
    void handleUserDeleted_jobSeeker_deletes_applications_and_resumes() {
        UserDeletedEvent event = new UserDeletedEvent(11L, "JOB_SEEKER");

        Application app1 = new Application();
        app1.setResumePublicId("pub1");

        Application app2 = new Application();
        app2.setResumePublicId(null);

        when(applicationRepository.findByUserId(11L)).thenReturn(List.of(app1, app2));

        consumer.handleUserDeleted(event);

        verify(cloudinaryService).deleteResume("pub1");
        verify(cloudinaryService, never()).deleteResume(null);
        verify(applicationRepository).deleteByUserId(11L);
    }

    @Test
    void handleUserDeleted_non_job_seeker_does_not_delete() {
        UserDeletedEvent event = new UserDeletedEvent(11L, "RECRUITER");

        consumer.handleUserDeleted(event);

        verify(applicationRepository, never()).findByUserId(anyLong());
        verify(applicationRepository, never()).deleteByUserId(anyLong());
        verify(cloudinaryService, never()).deleteResume(anyString());
    }

    @Test
    void handleUserDeleted_null_role_edge_case_does_not_delete() {
        UserDeletedEvent event = new UserDeletedEvent(11L, null);

        consumer.handleUserDeleted(event);

        verify(applicationRepository, never()).findByUserId(anyLong());
        verify(applicationRepository, never()).deleteByUserId(anyLong());
        verify(cloudinaryService, never()).deleteResume(anyString());
    }
}
