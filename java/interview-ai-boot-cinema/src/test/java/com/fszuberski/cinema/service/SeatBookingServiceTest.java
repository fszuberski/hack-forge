package com.fszuberski.cinema.service;

import com.fszuberski.cinema.controller.dto.CreateRequest;
import com.fszuberski.cinema.repository.SeatBooking;
import com.fszuberski.cinema.repository.SeatBookingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatBookingServiceTest {
    @Mock SeatBookingRepository repository;

    @Test
    void shouldReturnConfirmationGivenAnAvailableBooking() {
        // given: the store accepts this allocation
        var request = new CreateRequest("Ada", "matinee", "3", "8");
        when(repository.reserve(any(SeatBooking.class)))
                .thenAnswer(call -> call.getArgument(0));
        var service = new SeatBookingService(repository);

        // when: a customer requests a booking
        var result = service.create(request);

        // then: the response identifies the customer and allocation
        assertThat(result.name()).isEqualTo("Ada");
        assertThat(result.showCode()).isEqualTo(request.showCode());
        assertThat(result.reference()).isNotBlank();
    }
}
