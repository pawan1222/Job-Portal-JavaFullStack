package com.capg.ApplicationService.service;

import com.capg.ApplicationService.dto.JobDeletedEvent;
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
class JobDeletionConsumerTest {

    @Mock
    private ApplicationRepository repository;

    @Mock
    private CloudinaryService cloudinaryService;

    @InjectMocks
    private JobDeletionConsumer consumer;

    @Test
    void handleJobDeleted_deletes_applications_and_resumes() {
        JobDeletedEvent event = new JobDeletedEvent(100L);

        Application app1 = new Application();
        app1.setResumePublicId("pub2");

        Application app2 = new Application();
        app2.setResumePublicId(null);

        when(repository.findByJobId(100L)).thenReturn(List.of(app1, app2));

        consumer.handleJobDeleted(event);

        verify(cloudinaryService).deleteResume("pub2");
        verify(cloudinaryService, never()).deleteResume(null);
        verify(repository).deleteByJobId(100L);
    }
}
