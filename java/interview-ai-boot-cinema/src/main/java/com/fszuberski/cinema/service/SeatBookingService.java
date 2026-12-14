package com.fszuberski.cinema.service;

import com.fszuberski.cinema.controller.dto.Confirmation;
import com.fszuberski.cinema.controller.dto.CreateRequest;
import com.fszuberski.cinema.repository.SeatBooking;
import com.fszuberski.cinema.repository.SeatBookingRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SeatBookingService {
    private final SeatBookingRepository repository;

    public SeatBookingService(SeatBookingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Confirmation create(CreateRequest request) {
        var reference = UUID.randomUUID().toString().replace("-", "");
        var booking = new SeatBooking(reference, request.name(),
                request.showCode(),
                Integer.parseInt(request.seatRow()),
                Integer.parseInt(request.seatNumber()));
        return confirmation(repository.save(booking));
    }

    private Confirmation confirmation(SeatBooking saved) {
        return new Confirmation(saved.getReference(), saved.getName(),
                saved.getShowCode(),
                String.valueOf(saved.getSeatRow()),
                String.valueOf(saved.getSeatNumber()));
    }

    public Optional<Confirmation> find(String reference) {
        return repository.findFirstByReferenceStartingWith(reference).map(this::confirmation);
    }
}
