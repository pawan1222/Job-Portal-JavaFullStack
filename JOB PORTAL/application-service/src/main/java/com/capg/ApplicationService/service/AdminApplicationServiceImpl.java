package com.capg.ApplicationService.service;

import com.capg.ApplicationService.dto.ApplicationResponse;
import com.capg.ApplicationService.entity.Application;
import com.capg.ApplicationService.exception.ResourceNotFoundException;
import com.capg.ApplicationService.exception.UnauthorizedException;
import com.capg.ApplicationService.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminApplicationServiceImpl implements AdminApplicationService {

    private static final String ROLE_ADMIN = "ADMIN";

    private final ApplicationRepository repository;
    private final ModelMapper modelMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    public Page<ApplicationResponse> getAllApplications(Long authenticatedUserId, String role, int page, int size) {
        assertAdminRole(role);
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        return repository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Cacheable(value = "adminApplicationById", key = "#applicationId + ':' + #role")
    public ApplicationResponse getApplicationById(Long applicationId, Long authenticatedUserId, String role) {
        assertAdminRole(role);

        Application application = repository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));
        return toResponse(application);
    }

    @Override
    @CacheEvict(
            value = {"adminAllApplications", "adminApplicationById", "userApplications", "jobApplicants"},
            allEntries = true
    )
    public void deleteApplication(Long applicationId, Long authenticatedUserId, String role) {
        assertAdminRole(role);

        Application app = repository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        if (app.getResumePublicId() != null) {

            cloudinaryService.deleteResume(app.getResumePublicId());
        }

        repository.delete(app);

    }

    private ApplicationResponse toResponse(Application application) {
        return modelMapper.map(application, ApplicationResponse.class);
    }

    private void assertAdminRole(String role) {
        if (!ROLE_ADMIN.equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Only admins can access this resource");
        }
    }
}
