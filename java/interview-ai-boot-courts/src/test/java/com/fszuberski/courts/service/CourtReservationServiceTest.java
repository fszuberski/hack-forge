package com.fszuberski.courts.service;

import com.fszuberski.courts.controller.dto.CreateRequest;
import com.fszuberski.courts.repository.CourtReservation;
import com.fszuberski.courts.repository.CourtReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourtReservationServiceTest {
    @Mock CourtReservationRepository repository;

    @Test
    void shouldReturnConfirmationGivenAnAvailableBooking() {
        // given: the store accepts this allocation
        var request = new CreateRequest("Ada", "clay", "2027-06-01", "540", "600");
        when(repository.save(any(CourtReservation.class))).thenAnswer(call -> call.getArgument(0));
        var service = new CourtReservationService(repository);

        // when: a customer requests a booking
        var result = service.create(request);

        // then: the response identifies the customer and allocation
        assertThat(result.name()).isEqualTo("Ada");
        assertThat(result.court()).isEqualTo(request.court());
        assertThat(result.reference()).isNotBlank();
    }
}
