package com.fszuberski.lockers.service;

import com.fszuberski.lockers.controller.dto.CreateRequest;
import com.fszuberski.lockers.repository.LockerRental;
import com.fszuberski.lockers.repository.LockerRentalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LockerRentalServiceTest {
    @Mock
    LockerRentalRepository repository;

    @Test
    void shouldReturnConfirmationGivenAnAvailableBooking() {
        // given: the store accepts this allocation
        var request = new CreateRequest("Ada", "north", "4");
        when(repository.reserve(any(LockerRental.class))).thenAnswer(call -> call.getArgument(0));
        var service = new LockerRentalService(repository);

        // when: a customer requests a booking
        var result = service.create(request);

        // then: the response identifies the customer and allocation
        assertThat(result.name()).isEqualTo("Ada");
        assertThat(result.station()).isEqualTo(request.station());
        assertThat(result.reference()).isNotBlank();
    }
}
