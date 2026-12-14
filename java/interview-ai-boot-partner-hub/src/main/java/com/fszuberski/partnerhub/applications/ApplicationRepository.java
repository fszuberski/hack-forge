package com.fszuberski.partnerhub.applications;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<PartnerApplication, Long> {
    Optional<PartnerApplication> findByPartnerAndReference(String partner, String reference);
}
