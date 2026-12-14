package com.fszuberski.partnerhub.applications;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApplicationDirectory {
    private final ApplicationRepository applications;

    public ApplicationDirectory(ApplicationRepository applications) {
        this.applications = applications;
    }

    public PartnerApplication require(String partner, String reference) {
        return applications.findByPartnerAndReference(partner, reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
