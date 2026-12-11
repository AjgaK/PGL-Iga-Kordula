package iga.pgligakordula.service;

import iga.pgligakordula.dto.ReservationRequest;
import iga.pgligakordula.dto.ReservationResponse;
import iga.pgligakordula.event.ReservationCreatedEvent;
import iga.pgligakordula.exception.InvalidDepartureTimeException;
import iga.pgligakordula.exception.SeatNotAvailableException;
import iga.pgligakordula.exception.NotFoundException;
import iga.pgligakordula.model.Flight;
import iga.pgligakordula.model.Passenger;
import iga.pgligakordula.model.Reservation;
import iga.pgligakordula.repository.FlightRepository;
import iga.pgligakordula.repository.PassengerRepository;
import iga.pgligakordula.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final ReservationRepository reservationRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        return mapToResponseDTO(findReservationById(id));
    }

    public ReservationResponse createReservation(ReservationRequest reservationRequest) {
        Flight flight = findFlightById(reservationRequest.flightId());
        Passenger passenger = findPassengerById(reservationRequest.passengerId());
        String seatNumber = reservationRequest.seatNumber().trim().toUpperCase();

        validateDepartureTime(flight);
        validateSeatAvailable(flight.getId(), seatNumber, null);
        validateFlightCapacity(flight, null);

        Reservation reservation = Reservation.builder()
                .reservationNumber(generateReservationNumber())
                .flight(flight)
                .passenger(passenger)
                .seatNumber(seatNumber)
                .build();

        ReservationResponse response = mapToResponseDTO(reservationRepository.save(reservation));
        eventPublisher.publishEvent(
                new ReservationCreatedEvent(response)
        );
        return response;
    }

    public ReservationResponse updateReservation(Long id, ReservationRequest reservationRequest) {
        Reservation reservation = findReservationById(id);
        Flight flight = findFlightById(reservationRequest.flightId());
        Passenger passenger = findPassengerById(reservationRequest.passengerId());
        String seatNumber = reservationRequest.seatNumber().trim().toUpperCase();

        validateDepartureTime(reservation.getFlight());
        validateDepartureTime(flight);
        validateSeatAvailable(flight.getId(), seatNumber, id);
        validateFlightCapacity(flight, id);

        reservation.setFlight(flight);
        reservation.setPassenger(passenger);
        reservation.setSeatNumber(seatNumber);

        return mapToResponseDTO(reservationRepository.save(reservation));
    }

    public void deleteReservation(Long id) {
        Reservation reservation = findReservationById(id);
        reservationRepository.delete(reservation);
    }

    private ReservationResponse mapToResponseDTO(Reservation reservation) {
        Flight flight = reservation.getFlight();
        Passenger passenger = reservation.getPassenger();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationNumber(),
                reservation.getSeatNumber(),
                flight.getId(),
                flight.getFlightNumber(),
                flight.getDepartureTime(),
                passenger.getId(),
                passenger.getFirstName() + " " + passenger.getLastName(),
                passenger.getEmail(),
                passenger.getPhoneNumber(),
                reservation.hasDeparted()
        );
    }

    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation with id " + id + " not found."));
    }

    private Flight findFlightById(Long id){
        return flightRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Flight with id " + id + " not found."));
    }

    private Passenger findPassengerById(Long id){
        return passengerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Passenger with id " + id + " not found."));
    }

    private void validateDepartureTime(Flight flight) {
        if (!flight.getDepartureTime().isAfter(LocalDateTime.now())) {
            throw new InvalidDepartureTimeException(
                    "The flight has already departed."
            );
        }
    }

    private void validateSeatAvailable(Long flightId, String seatNumber, Long reservationId) {
        boolean isReserved;

        if(reservationId == null) {
            isReserved = reservationRepository.existsByFlightIdAndSeatNumber(flightId, seatNumber);
        } else {
            isReserved = reservationRepository.existsByFlightIdAndSeatNumberAndIdNot(flightId, seatNumber, reservationId);
        }

        if(isReserved) {
            throw new SeatNotAvailableException("Seat " + seatNumber + " is already reserved.");
        }
    }

    private void validateFlightCapacity(Flight flight, Long reservationId) {
        long reservedSeats;

        if (reservationId == null) {
            reservedSeats = reservationRepository.countByFlightId(flight.getId());
        } else {
            reservedSeats = reservationRepository.countByFlightIdAndIdNot(flight.getId(), reservationId);
        }

        if (reservedSeats >= flight.getTotalSeats()) {
            throw new SeatNotAvailableException("There are no available seats on this flight.");
        }
    }

    private String generateReservationNumber() {
        return "RESERVATION-" + UUID.randomUUID();
    }
}