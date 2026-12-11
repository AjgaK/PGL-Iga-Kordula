package iga.pgligakordula.config;

import iga.pgligakordula.model.Flight;
import iga.pgligakordula.model.FlightType;
import iga.pgligakordula.model.Passenger;
import iga.pgligakordula.model.Reservation;
import iga.pgligakordula.repository.FlightRepository;
import iga.pgligakordula.repository.PassengerRepository;
import iga.pgligakordula.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
        name = "app.seed-data",
        havingValue = "true"
)
public class DataInitializer implements CommandLineRunner {

    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final ReservationRepository reservationRepository;

    @Override
    @Transactional
    public void run(String... args) {

        if (passengerRepository.count() > 0
                || flightRepository.count() > 0
                || reservationRepository.count() > 0) {
            return;
        }

        List<Passenger> passengers = createPassengers();
        List<Flight> flights = createFlights();

        createReservations(passengers, flights);
    }

    private List<Passenger> createPassengers() {
        return passengerRepository.saveAll(List.of(
                Passenger.builder()
                        .firstName("Stefan")
                        .lastName("Batory")
                        .email("stefan.batory@gmail.com")
                        .phoneNumber("+48500000001")
                        .build(),

                Passenger.builder()
                        .firstName("Jan")
                        .lastName("Sobieski")
                        .email("jan.sobieski@gmail.com")
                        .phoneNumber("+48500000002")
                        .build(),

                Passenger.builder()
                        .firstName("Kazimierz")
                        .lastName("Wielki")
                        .email("kazimierz.wielki@gmail.com")
                        .phoneNumber("+48500000003")
                        .build(),

                Passenger.builder()
                        .firstName("Boleslaw")
                        .lastName("Chrobry")
                        .email("boleslaw.chrobry@gmail.com")
                        .phoneNumber("+48500000004")
                        .build(),

                Passenger.builder()
                        .firstName("Wladyslaw")
                        .lastName("Jagiello")
                        .email("wladyslaw.jagiello@gmail.com")
                        .phoneNumber("+48500000005")
                        .build(),

                Passenger.builder()
                        .firstName("Zygmunt")
                        .lastName("Stary")
                        .email("zygmunt.stary@gmail.com")
                        .phoneNumber("+48500000006")
                        .build()
        ));
    }

    private List<Flight> createFlights() {
        return flightRepository.saveAll(List.of(
                Flight.builder()
                        .flightNumber("LO535")
                        .departurePlace("WAW")
                        .arrivalPlace("BUD")
                        .durationMinutes(85)
                        .departureTime(LocalDateTime.now().plusDays(7))
                        .flightType(FlightType.ONE_WAY)
                        .totalSeats(120)
                        .build(),

                Flight.builder()
                        .flightNumber("LO223")
                        .departurePlace("WAW")
                        .arrivalPlace("VIE")
                        .durationMinutes(90)
                        .departureTime(LocalDateTime.now().plusDays(3))
                        .flightType(FlightType.ROUND_TRIP)
                        .totalSeats(150)
                        .build(),

                Flight.builder()
                        .flightNumber("LO391")
                        .departurePlace("WAW")
                        .arrivalPlace("BER")
                        .durationMinutes(80)
                        .departureTime(LocalDateTime.now().plusDays(5))
                        .flightType(FlightType.ONE_WAY)
                        .totalSeats(100)
                        .build(),

                Flight.builder()
                        .flightNumber("LO771")
                        .departurePlace("WAW")
                        .arrivalPlace("VNO")
                        .durationMinutes(65)
                        .departureTime(LocalDateTime.now().plusDays(10))
                        .flightType(FlightType.ROUND_TRIP)
                        .totalSeats(80)
                        .build(),

                Flight.builder()
                        .flightNumber("LO303")
                        .departurePlace("WAW")
                        .arrivalPlace("FCO")
                        .durationMinutes(145)
                        .departureTime(LocalDateTime.now().minusDays(2))
                        .flightType(FlightType.ONE_WAY)
                        .totalSeats(180)
                        .build(),

                Flight.builder()
                        .flightNumber("LO281")
                        .departurePlace("WAW")
                        .arrivalPlace("LHR")
                        .durationMinutes(165)
                        .departureTime(LocalDateTime.now().plusDays(14))
                        .flightType(FlightType.ONE_WAY)
                        .totalSeats(2)
                        .build()
        ));
    }

    private void createReservations(
            List<Passenger> passengers,
            List<Flight> flights) {

        reservationRepository.saveAll(List.of(
                Reservation.builder()
                        .reservationNumber("RESERVATION-1576")
                        .passenger(passengers.get(0))
                        .flight(flights.get(0))
                        .seatNumber("7B")
                        .build(),

                Reservation.builder()
                        .reservationNumber("RESERVATION-1683")
                        .passenger(passengers.get(1))
                        .flight(flights.get(1))
                        .seatNumber("12A")
                        .build(),

                Reservation.builder()
                        .reservationNumber("RESERVATION-1333")
                        .passenger(passengers.get(2))
                        .flight(flights.get(2))
                        .seatNumber("5C")
                        .build(),

                Reservation.builder()
                        .reservationNumber("RESERVATION-1025")
                        .passenger(passengers.get(3))
                        .flight(flights.get(2))
                        .seatNumber("5D")
                        .build(),

                Reservation.builder()
                        .reservationNumber("RESERVATION-1386")
                        .passenger(passengers.get(4))
                        .flight(flights.get(3))
                        .seatNumber("9A")
                        .build(),

                Reservation.builder()
                        .reservationNumber("RESERVATION-1506")
                        .passenger(passengers.get(5))
                        .flight(flights.get(4))
                        .seatNumber("15B")
                        .build(),

                Reservation.builder()
                        .reservationNumber("RESERVATION-001")
                        .passenger(passengers.get(0))
                        .flight(flights.get(5))
                        .seatNumber("1A")
                        .build(),

                Reservation.builder()
                        .reservationNumber("RESERVATION-002")
                        .passenger(passengers.get(1))
                        .flight(flights.get(5))
                        .seatNumber("1B")
                        .build()
        ));
    }
}
