package iga.pgligakordula.service;

import iga.pgligakordula.dto.FlightRequest;
import iga.pgligakordula.dto.FlightResponse;
import iga.pgligakordula.exception.InvalidDepartureTimeException;
import iga.pgligakordula.exception.NotFoundException;
import iga.pgligakordula.model.Flight;
import iga.pgligakordula.model.FlightType;
import iga.pgligakordula.repository.FlightRepository;
import iga.pgligakordula.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @InjectMocks
    private FlightService flightService;
    private Flight flight;
    private FlightRequest flightRequest;
    private LocalDateTime departureTime;

    @BeforeEach
    void setUp() {
        departureTime = LocalDateTime.now().plusDays(7);

        flight = Flight.builder()
                .id(1L)
                .departurePlace("WAW")
                .arrivalPlace("BUD")
                .durationMinutes(85)
                .departureTime(departureTime)
                .flightNumber("LO535")
                .flightType(FlightType.ONE_WAY)
                .totalSeats(120)
                .build();

        flightRequest = new FlightRequest(
                "WAW",
                "BUD",
                85,
                departureTime,
                "LO535",
                FlightType.ONE_WAY,
                120
        );
    }

    @Test
    void shouldReturnAllFlights() {
        when(flightRepository.findAll())
                .thenReturn(List.of(flight));

        List<FlightResponse> result =
                flightService.getAllFlights();

        assertEquals(1, result.size());
        assertEquals("LO535", result.getFirst().flightNumber());
    }

    @Test
    void shouldReturnFlightById() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        FlightResponse result =
                flightService.getFlightById(1L);

        assertEquals(1L, result.id());
        assertEquals("WAW", result.departurePlace());
        assertEquals("BUD", result.arrivalPlace());
        assertEquals(85, result.durationMinutes());
        assertEquals("LO535", result.flightNumber());
        assertEquals(120, result.totalSeats());
    }

    @Test
    void shouldThrowExceptionWhenFlightNotFound() {
        when(flightRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> flightService.getFlightById(99L)
        );
    }

    @Test
    void shouldCreateFlight() {
        when(flightRepository.save(any(Flight.class)))
                .thenAnswer(invocation -> {
                    Flight saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        FlightResponse result =
                flightService.createFlight(flightRequest);

        assertEquals(1L, result.id());
        assertEquals("WAW", result.departurePlace());
        assertEquals("BUD", result.arrivalPlace());
        assertEquals(85, result.durationMinutes());
        assertEquals(departureTime, result.departureTime());
        assertEquals("LO535", result.flightNumber());
        assertEquals(FlightType.ONE_WAY, result.flightType());
        assertEquals(120, result.totalSeats());

        verify(flightRepository).save(any(Flight.class));
    }

    @Test
    void shouldRejectFlightWithSameAirports() {
        FlightRequest invalidRequest = new FlightRequest(
                "WAW",
                "waw",
                85,
                departureTime,
                "LO535",
                FlightType.ONE_WAY,
                120
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> flightService.createFlight(invalidRequest)
        );

        verify(flightRepository, never()).save(any(Flight.class));
    }

    @Test
    void shouldRejectFlightWithPastDepartureTime() {
        FlightRequest invalidRequest = new FlightRequest(
                "WAW",
                "BUD",
                85,
                LocalDateTime.now().minusDays(1),
                "LO535",
                FlightType.ONE_WAY,
                120
        );

        assertThrows(
                InvalidDepartureTimeException.class,
                () -> flightService.createFlight(invalidRequest)
        );

        verify(flightRepository, never()).save(any(Flight.class));
    }

    @Test
    void shouldUpdateFlight() {
        FlightRequest updatedRequest = new FlightRequest(
                "WAW",
                "VIE",
                90,
                departureTime.plusHours(2),
                "LO223",
                FlightType.ONE_WAY,
                150
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(flightRepository.save(any(Flight.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FlightResponse result =
                flightService.updateFlight(1L, updatedRequest);

        assertEquals("VIE", result.arrivalPlace());
        assertEquals(90, result.durationMinutes());
        assertEquals("LO223", result.flightNumber());
        assertEquals(150, result.totalSeats());
        assertEquals(
                departureTime.plusHours(2),
                result.departureTime()
        );

        verify(flightRepository).save(flight);
    }

    @Test
    void shouldDeleteFlight() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        flightService.deleteFlight(1L);

        verify(flightRepository).delete(flight);
    }
}
