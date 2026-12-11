package iga.pgligakordula.service;

import iga.pgligakordula.dto.PassengerRequest;
import iga.pgligakordula.dto.PassengerResponse;
import iga.pgligakordula.exception.NotFoundException;
import iga.pgligakordula.model.Passenger;
import iga.pgligakordula.repository.PassengerRepository;
import iga.pgligakordula.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(value = MockitoExtension.class)
class PassengerServiceTest {

    @Mock
    private PassengerRepository passengerRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @InjectMocks
    private PassengerService passengerService;
    private Passenger passenger;
    private PassengerRequest passengerRequest;

    @BeforeEach
    void setUp() {
        passenger = Passenger.builder()
                .id(1L)
                .firstName("Stefan")
                .lastName("Batory")
                .email("stefan.batory@gmail.com")
                .phoneNumber("+48500000001")
                .build();

        passengerRequest = new PassengerRequest(
                "Stefan",
                "Batory",
                "stefan.batory@gmail.com",
                "+48500000001"
        );
    }

    @Test
    void shouldReturnAllPassengers() {
        when(passengerRepository.findAll())
                .thenReturn(List.of(passenger));

        List<PassengerResponse> result =
                passengerService.getAllPassengers();

        assertEquals(1, result.size());
        assertEquals("Stefan", result.getFirst().firstName());
        assertEquals("Batory", result.getFirst().lastName());
    }

    @Test
    void shouldReturnPassengerById() {
        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        PassengerResponse result =
                passengerService.getPassengerById(1L);

        assertEquals(1L, result.id());
        assertEquals("Stefan", result.firstName());
        assertEquals("Batory", result.lastName());
        assertEquals("stefan.batory@gmail.com", result.email());
        assertEquals("+48500000001", result.phoneNumber());
    }

    @Test
    void shouldThrowExceptionWhenPassengerNotFound() {
        when(passengerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> passengerService.getPassengerById(99L)
        );
    }

    @Test
    void shouldCreatePassenger() {
        when(passengerRepository.save(any(Passenger.class)))
                .thenAnswer(invocation -> {
                    Passenger saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        PassengerResponse result =
                passengerService.createPassenger(passengerRequest);

        assertEquals(1L, result.id());
        assertEquals("Stefan", result.firstName());
        assertEquals("Batory", result.lastName());
        assertEquals("stefan.batory@gmail.com", result.email());
        assertEquals("+48500000001", result.phoneNumber());

        verify(passengerRepository).save(any(Passenger.class));
    }

    @Test
    void shouldUpdatePassenger() {
        PassengerRequest updatedRequest = new PassengerRequest(
                "Stefan",
                "Batory",
                "batory@gmail.com",
                "+48500000002"
        );

        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        when(passengerRepository.save(any(Passenger.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PassengerResponse result =
                passengerService.updatePassenger(1L, updatedRequest);

        assertEquals("batory@gmail.com", result.email());
        assertEquals("+48500000002", result.phoneNumber());

        verify(passengerRepository).save(passenger);
    }

    @Test
    void shouldDeletePassenger() {
        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        passengerService.deletePassenger(1L);

        verify(passengerRepository).delete(passenger);
    }
}
