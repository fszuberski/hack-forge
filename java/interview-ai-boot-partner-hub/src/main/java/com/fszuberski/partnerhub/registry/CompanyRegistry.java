package com.fszuberski.partnerhub.registry;

import java.util.Optional;

interface CompanyRegistry {
    Optional<CompanyProfile> find(String companyNumber);
}
