package com.fszuberski.venueops.gates;

import com.fszuberski.venueops.reservations.ReservationRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class GateService {
    private final ReservationRepository reservations;
    private final AdmissionLog log;

    GateService(ReservationRepository reservations, AdmissionLog log) {
        this.reservations = reservations;
        this.log = log;
    }

    @Transactional
    public Admission admit(String reference, String gate) {
        var reservation = reservations.require(reference);
        if (!reservation.confirmed()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not confirmed");
        }
        try {
            log.record(reference, gate);
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already admitted");
        }
        return new Admission(reference, gate);
    }
}
