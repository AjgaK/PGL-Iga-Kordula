package iga.pgligakordula.repository;

import iga.pgligakordula.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByFlightIdAndSeatNumber(Long flightId, String seatNumber);

    boolean existsByFlightIdAndSeatNumberAndIdNot(Long flightId, String seatNumber, Long id);

    boolean existsByPassengerId(Long passengerId);

    boolean existsByFlightId(Long flightId);

    long countByFlightId(Long flightId);

    long countByFlightIdAndIdNot(Long flightId, Long id);
}
