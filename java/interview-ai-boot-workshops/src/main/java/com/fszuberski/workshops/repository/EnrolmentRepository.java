package com.fszuberski.workshops.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrolmentRepository extends JpaRepository<Enrolment, Long> {
    Optional<Enrolment> findByReference(String reference);
    List<Enrolment> findByWorkshopOrderByMemberCodeDesc(String workshop);
}
