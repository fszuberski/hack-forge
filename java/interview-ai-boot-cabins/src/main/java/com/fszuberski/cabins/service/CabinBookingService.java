package com.fszuberski.cabins.service;

import com.fszuberski.cabins.controller.dto.Confirmation;
import com.fszuberski.cabins.controller.dto.CreateRequest;
import com.fszuberski.cabins.repository.CabinBooking;
import com.fszuberski.cabins.repository.CabinBookingRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CabinBookingService {
    private final CabinBookingRepository repository;

    public CabinBookingService(CabinBookingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Confirmation create(CreateRequest request) {
        var reference = UUID.randomUUID().toString().replace("-", "");
        var booking = new CabinBooking(reference, request.name(),
                request.sailing(),
                Integer.parseInt(request.deck()),
                Integer.parseInt(request.cabin()));
        return confirmation(repository.save(booking));
    }

    private Confirmation confirmation(CabinBooking saved) {
        return new Confirmation(saved.getReference(), saved.getName(),
                saved.getSailing(),
                String.valueOf(saved.getDeck()),
                String.valueOf(saved.getCabin()));
    }

    public List<String> occupied(String sailing, int deck) {
        return repository.findBySailingAndDeck(sailing, deck).stream()
                .map(booking -> String.valueOf(booking.getCabin()))
                .sorted()
                .toList();
    }
}
