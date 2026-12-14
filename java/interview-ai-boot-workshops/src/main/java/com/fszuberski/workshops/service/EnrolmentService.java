package com.fszuberski.workshops.service;

import com.fszuberski.workshops.controller.dto.Confirmation;
import com.fszuberski.workshops.controller.dto.CreateRequest;
import com.fszuberski.workshops.repository.Enrolment;
import com.fszuberski.workshops.repository.EnrolmentRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EnrolmentService {
    private final EnrolmentRepository repository;

    public EnrolmentService(EnrolmentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Confirmation create(CreateRequest request) {
        var reference = UUID.randomUUID().toString().replace("-", "");
        var booking = new Enrolment(reference, request.name(),
                request.workshop(),
                request.memberCode(),
                Integer.parseInt(request.seats()));
        return confirmation(repository.save(booking));
    }

    private Confirmation confirmation(Enrolment saved) {
        return new Confirmation(saved.getReference(), saved.getName(),
                saved.getWorkshop(),
                saved.getMemberCode(),
                String.valueOf(saved.getSeats()));
    }

    public List<String> roster(String code) {
        return repository.findByWorkshopOrderByMemberCodeDesc(code).stream()
                .map(Enrolment::getMemberCode)
                .toList();
    }
}
