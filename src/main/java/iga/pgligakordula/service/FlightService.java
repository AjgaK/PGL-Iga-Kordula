package iga.pgligakordula.service;

import iga.pgligakordula.dto.FlightRequest;
import iga.pgligakordula.dto.FlightResponse;
import iga.pgligakordula.exception.ExistingReservationsException;
import iga.pgligakordula.exception.InvalidDepartureTimeException;
import iga.pgligakordula.exception.NotFoundException;
import iga.pgligakordula.model.Flight;
import iga.pgligakordula.repository.FlightRepository;
import iga.pgligakordula.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FlightService {
    private final FlightRepository flightRepository;
    private final ReservationRepository reservationRepository;

    @Transactional(readOnly = true)
    public List<FlightResponse> getAllFlights() {
        return flightRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public FlightResponse getFlightById(Long id){
        return mapToResponseDTO(findFlightById(id));
    }

    public FlightResponse createFlight(FlightRequest flightRequest) {
        validateAirports(flightRequest);
        validateDepartureTime(flightRequest);

        Flight flight = Flight.builder()
                .departurePlace(flightRequest.departurePlace())
                .arrivalPlace(flightRequest.arrivalPlace())
                .durationMinutes(flightRequest.durationMinutes())
                .departureTime(flightRequest.departureTime())
                .flightNumber(flightRequest.flightNumber())
                .flightType(flightRequest.flightType())
                .totalSeats(flightRequest.totalSeats())
                .build();
        return mapToResponseDTO(flightRepository.save(flight));
    }

    public FlightResponse updateFlight(Long id, FlightRequest flightRequest) {
        Flight flight = findFlightById(id);

        validateAirports(flightRequest);
        if (flightRequest.totalSeats() < reservationRepository.countByFlightId(id)) {
            throw new IllegalArgumentException("Seat capacity cannot be lower than the number of reservations.");
        }

        flight.setDeparturePlace(flightRequest.departurePlace());
        flight.setArrivalPlace(flightRequest.arrivalPlace());
        flight.setDurationMinutes(flightRequest.durationMinutes());
        flight.setDepartureTime(flightRequest.departureTime());
        flight.setFlightNumber(flightRequest.flightNumber());
        flight.setFlightType(flightRequest.flightType());
        flight.setTotalSeats(flightRequest.totalSeats());

        return mapToResponseDTO(flightRepository.save(flight));
    }

    public void deleteFlight(Long id) {
        Flight flight = findFlightById(id);
        if (reservationRepository.existsByFlightId(id)) {
            throw new ExistingReservationsException("Flight has existing reservations and can't be deleted.");
        }
        flightRepository.delete(flight);
    }

    private FlightResponse mapToResponseDTO(Flight flight) {
        return new FlightResponse(
                flight.getId(),
                flight.getDeparturePlace(),
                flight.getArrivalPlace(),
                flight.getDurationMinutes(),
                flight.getDepartureTime(),
                flight.getFlightNumber(),
                flight.getFlightType(),
                flight.getTotalSeats()
        );
    }

    private Flight findFlightById(Long id){
        return flightRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Flight with id " + id + " not found."));
    }

    private void validateAirports(FlightRequest flightRequest) {
        if (flightRequest.departurePlace()
                .equalsIgnoreCase(flightRequest.arrivalPlace())) {
            throw new IllegalArgumentException(
                    "Departure and arrival airports must be different."
            );
        }
    }

    private void validateDepartureTime(FlightRequest flightRequest) {
        if (!flightRequest.departureTime().isAfter(LocalDateTime.now())) {
            throw new InvalidDepartureTimeException(
                    "Departure time must be in the future."
            );
        }
    }
}