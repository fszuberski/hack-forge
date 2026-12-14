package com.fszuberski.partnerhub.applications;

import org.springframework.stereotype.Service;

@Service
public class SubmissionService {
    private final ApplicationDirectory directory;
    private final ApplicationRepository applications;

    public SubmissionService(ApplicationDirectory directory, ApplicationRepository applications) {
        this.directory = directory;
        this.applications = applications;
    }

    public ApplicationView submit(String partner, String reference, SubmissionRequest request) {
        var application = directory.require(partner, reference);
        application.submit();
        return applications.save(application).view();
    }
}
