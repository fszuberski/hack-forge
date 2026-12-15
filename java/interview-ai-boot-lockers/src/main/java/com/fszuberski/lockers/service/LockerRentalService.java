package com.fszuberski.lockers.service;

import com.fszuberski.lockers.controller.dto.Confirmation;
import com.fszuberski.lockers.controller.dto.CreateRequest;
import com.fszuberski.lockers.repository.LockerRental;
import com.fszuberski.lockers.repository.LockerRentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LockerRentalService {
    private final LockerRentalRepository repository;

    public LockerRentalService(LockerRentalRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Confirmation create(CreateRequest request) {
        var reference = UUID.randomUUID().toString().replace("-", "");
        var booking = new LockerRental(reference, request.name().split(" ")[0],
                request.station(),
                Integer.parseInt(request.lockerNumber()));
        return confirmation(repository.reserve(booking));
    }

    public Optional<Confirmation> find(String reference) {
        return repository.findByReference(reference).map(this::confirmation);
    }

    @Transactional
    public boolean collect(String reference) {
        return repository.markCollectedIfActive(reference) == 1 || repository.existsByReference(reference);
    }

    private Confirmation confirmation(LockerRental saved) {
        return new Confirmation(saved.getReference(), saved.getName(),
                saved.getStation(),
                String.valueOf(saved.getLockerNumber()),
                saved.getState());
    }
}
