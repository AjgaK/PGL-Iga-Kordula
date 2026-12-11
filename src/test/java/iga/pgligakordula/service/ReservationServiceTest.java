package iga.pgligakordula.service;

import iga.pgligakordula.dto.ReservationRequest;
import iga.pgligakordula.dto.ReservationResponse;
import iga.pgligakordula.event.ReservationCreatedEvent;
import iga.pgligakordula.exception.InvalidDepartureTimeException;
import iga.pgligakordula.exception.NotFoundException;
import iga.pgligakordula.exception.SeatNotAvailableException;
import iga.pgligakordula.model.Flight;
import iga.pgligakordula.model.FlightType;
import iga.pgligakordula.model.Passenger;
import iga.pgligakordula.model.Reservation;
import iga.pgligakordula.repository.FlightRepository;
import iga.pgligakordula.repository.PassengerRepository;
import iga.pgligakordula.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ReservationService reservationService;

    private Flight flight;
    private Passenger passenger;
    private Reservation reservation;
    private ReservationRequest reservationRequest;

    @BeforeEach
    void setUp() {
        flight = Flight.builder()
                .id(1L)
                .departurePlace("WAW")
                .arrivalPlace("BUD")
                .durationMinutes(85)
                .departureTime(LocalDateTime.now().plusDays(7))
                .flightNumber("LO535")
                .flightType(FlightType.ONE_WAY)
                .totalSeats(120)
                .build();

        passenger = Passenger.builder()
                .id(1L)
                .firstName("Stefan")
                .lastName("Batory")
                .email("stefan.batory@gmail.com")
                .phoneNumber("+48500000001")
                .build();

        reservation = Reservation.builder()
                .id(1L)
                .reservationNumber("RESERVATION-1576")
                .flight(flight)
                .passenger(passenger)
                .seatNumber("7B")
                .build();

        reservationRequest = new ReservationRequest(
                "7B",
                1L,
                1L
        );
    }

    @Test
    void shouldReturnAllReservations() {
        when(reservationRepository.findAll())
                .thenReturn(List.of(reservation));

        List<ReservationResponse> result =
                reservationService.getAllReservations();

        assertEquals(1, result.size());
        assertEquals("7B", result.getFirst().seatNumber());
        assertEquals(
                "RESERVATION-1576",
                result.getFirst().reservationNumber()
        );
    }

    @Test
    void shouldReturnReservationById() {
        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(reservation));

        ReservationResponse result =
                reservationService.getReservationById(1L);

        assertEquals(1L, result.id());
        assertEquals("RESERVATION-1576", result.reservationNumber());
        assertEquals("7B", result.seatNumber());
        assertEquals("LO535", result.flightNumber());
        assertEquals("Stefan Batory", result.passengerFullName());
        assertEquals(
                "stefan.batory@gmail.com",
                result.passengerEmail()
        );
        assertFalse(result.hasDeparted());
    }

    @Test
    void shouldThrowExceptionWhenReservationNotFound() {
        when(reservationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> reservationService.getReservationById(99L)
        );
    }

    @Test
    void shouldCreateReservationAndPublishEvent() {
        mockFlightAndPassenger();

        when(reservationRepository
                .existsByFlightIdAndSeatNumber(1L, "7B"))
                .thenReturn(false);

        when(reservationRepository.countByFlightId(1L))
                .thenReturn(0L);

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> {
                    Reservation saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        ReservationResponse result =
                reservationService.createReservation(reservationRequest);

        assertEquals(1L, result.id());
        assertEquals("7B", result.seatNumber());
        assertEquals("LO535", result.flightNumber());
        assertEquals("Stefan Batory", result.passengerFullName());

        assertNotNull(result.reservationNumber());
        assertTrue(
                result.reservationNumber().startsWith("RESERVATION-")
        );

        verify(reservationRepository).save(any(Reservation.class));

        ArgumentCaptor<ReservationCreatedEvent> eventCaptor =
                ArgumentCaptor.forClass(ReservationCreatedEvent.class);

        verify(eventPublisher).publishEvent(eventCaptor.capture());

        assertEquals(result, eventCaptor.getValue().reservation());
    }

    @Test
    void shouldRejectReservationWhenFlightNotFound() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> reservationService
                        .createReservation(reservationRequest)
        );

        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectReservationWhenPassengerNotFound() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(passengerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> reservationService
                        .createReservation(reservationRequest)
        );

        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectReservationWhenSeatIsAlreadyReserved() {
        mockFlightAndPassenger();

        when(reservationRepository
                .existsByFlightIdAndSeatNumber(1L, "7B"))
                .thenReturn(true);

        assertThrows(
                SeatNotAvailableException.class,
                () -> reservationService
                        .createReservation(reservationRequest)
        );

        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectReservationWhenFlightIsFull() {
        mockFlightAndPassenger();

        when(reservationRepository
                .existsByFlightIdAndSeatNumber(1L, "7B"))
                .thenReturn(false);

        when(reservationRepository.countByFlightId(1L))
                .thenReturn(120L);

        assertThrows(
                SeatNotAvailableException.class,
                () -> reservationService
                        .createReservation(reservationRequest)
        );

        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectReservationWhenFlightHasDeparted() {
        flight.setDepartureTime(LocalDateTime.now().minusDays(1));

        mockFlightAndPassenger();

        assertThrows(
                InvalidDepartureTimeException.class,
                () -> reservationService
                        .createReservation(reservationRequest)
        );

        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldNormalizeSeatNumber() {
        ReservationRequest request = new ReservationRequest(
                " 7b ",
                1L,
                1L
        );

        mockFlightAndPassenger();

        when(reservationRepository
                .existsByFlightIdAndSeatNumber(1L, "7B"))
                .thenReturn(false);

        when(reservationRepository.countByFlightId(1L))
                .thenReturn(0L);

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse result =
                reservationService.createReservation(request);

        assertEquals("7B", result.seatNumber());

        verify(reservationRepository)
                .existsByFlightIdAndSeatNumber(1L, "7B");
    }

    @Test
    void shouldUpdateReservationWithoutChangingSeat() {
        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(reservation));

        mockFlightAndPassenger();

        when(reservationRepository
                .existsByFlightIdAndSeatNumberAndIdNot(
                        1L, "7B", 1L))
                .thenReturn(false);

        when(reservationRepository
                .countByFlightIdAndIdNot(1L, 1L))
                .thenReturn(119L);

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse result =
                reservationService.updateReservation(
                        1L, reservationRequest
                );

        assertEquals("7B", result.seatNumber());
        assertEquals("RESERVATION-1576", result.reservationNumber());

        verify(reservationRepository)
                .existsByFlightIdAndSeatNumberAndIdNot(
                        1L, "7B", 1L);

        verify(reservationRepository).save(reservation);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldUpdateReservationWithNewSeat() {
        ReservationRequest updatedRequest =
                new ReservationRequest("8A", 1L, 1L);

        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(reservation));

        mockFlightAndPassenger();

        when(reservationRepository
                .existsByFlightIdAndSeatNumberAndIdNot(
                        1L, "8A", 1L))
                .thenReturn(false);

        when(reservationRepository
                .countByFlightIdAndIdNot(1L, 1L))
                .thenReturn(20L);

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse result =
                reservationService.updateReservation(
                        1L, updatedRequest
                );

        assertEquals("8A", result.seatNumber());
        assertEquals("RESERVATION-1576", result.reservationNumber());

        verify(reservationRepository).save(reservation);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectUpdateWhenNewSeatIsAlreadyReserved() {
        ReservationRequest updatedRequest =
                new ReservationRequest("8A", 1L, 1L);

        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(reservation));

        mockFlightAndPassenger();

        when(reservationRepository
                .existsByFlightIdAndSeatNumberAndIdNot(
                        1L, "8A", 1L))
                .thenReturn(true);

        assertThrows(
                SeatNotAvailableException.class,
                () -> reservationService.updateReservation(
                        1L, updatedRequest
                )
        );

        assertEquals("7B", reservation.getSeatNumber());

        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectUpdateWhenFlightHasDeparted() {
        flight.setDepartureTime(LocalDateTime.now().minusDays(1));

        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(reservation));

        mockFlightAndPassenger();

        assertThrows(
                InvalidDepartureTimeException.class,
                () -> reservationService.updateReservation(
                        1L, reservationRequest
                )
        );

        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldDeleteReservation() {
        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(reservation));

        reservationService.deleteReservation(1L);

        verify(reservationRepository).delete(reservation);
        verifyNoInteractions(eventPublisher);
    }

    private void mockFlightAndPassenger() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));
    }
}
