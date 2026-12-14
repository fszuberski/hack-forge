package com.fszuberski.courts.service;

import com.fszuberski.courts.controller.dto.Confirmation;
import com.fszuberski.courts.controller.dto.CreateRequest;
import com.fszuberski.courts.repository.CourtReservation;
import com.fszuberski.courts.repository.CourtReservationRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CourtReservationService {
    private final CourtReservationRepository repository;

    public CourtReservationService(CourtReservationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Confirmation create(CreateRequest request) {
        var reference = UUID.randomUUID().toString().replace("-", "");
        var booking = new CourtReservation(reference, request.name(),
                request.court(),
                LocalDate.parse(request.playDate()),
                Integer.parseInt(request.startMinute()),
                Integer.parseInt(request.endMinute()));
        return confirmation(repository.save(booking));
    }

    private Confirmation confirmation(CourtReservation saved) {
        return new Confirmation(saved.getReference(), saved.getName(),
                saved.getCourt(),
                String.valueOf(saved.getPlayDate()),
                String.valueOf(saved.getStartMinute()),
                String.valueOf(saved.getEndMinute()));
    }

    public long reservationCount(String court) {
        return repository.count();
    }
}
