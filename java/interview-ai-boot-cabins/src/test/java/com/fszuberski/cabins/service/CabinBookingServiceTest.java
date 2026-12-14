package com.fszuberski.cabins.service;

import com.fszuberski.cabins.controller.dto.CreateRequest;
import com.fszuberski.cabins.repository.CabinBooking;
import com.fszuberski.cabins.repository.CabinBookingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CabinBookingServiceTest {
    @Mock CabinBookingRepository repository;

    @Test
    void shouldReturnConfirmationGivenAnAvailableBooking() {
        // given: the store accepts this allocation
        var request = new CreateRequest("Ada", "morning", "2", "7");
        when(repository.save(any(CabinBooking.class))).thenAnswer(call -> call.getArgument(0));
        var service = new CabinBookingService(repository);

        // when: a customer requests a booking
        var result = service.create(request);

        // then: the response identifies the customer and allocation
        assertThat(result.name()).isEqualTo("Ada");
        assertThat(result.sailing()).isEqualTo(request.sailing());
        assertThat(result.reference()).isNotBlank();
    }
}
