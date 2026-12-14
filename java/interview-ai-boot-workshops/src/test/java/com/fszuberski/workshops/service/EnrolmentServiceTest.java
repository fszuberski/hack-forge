package com.fszuberski.workshops.service;

import com.fszuberski.workshops.controller.dto.CreateRequest;
import com.fszuberski.workshops.repository.Enrolment;
import com.fszuberski.workshops.repository.EnrolmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrolmentServiceTest {
    @Mock EnrolmentRepository repository;

    @Test
    void shouldReturnConfirmationGivenAnAvailableBooking() {
        // given: the store accepts this allocation
        var request = new CreateRequest("Ada", "ceramics", "m7", "2");
        when(repository.save(any(Enrolment.class))).thenAnswer(call -> call.getArgument(0));
        var service = new EnrolmentService(repository);

        // when: a customer requests a booking
        var result = service.create(request);

        // then: the response identifies the customer and allocation
        assertThat(result.name()).isEqualTo("Ada");
        assertThat(result.workshop()).isEqualTo(request.workshop());
        assertThat(result.reference()).isNotBlank();
    }
}
