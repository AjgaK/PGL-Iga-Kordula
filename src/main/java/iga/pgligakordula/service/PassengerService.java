package iga.pgligakordula.service;

import iga.pgligakordula.dto.PassengerRequest;
import iga.pgligakordula.dto.PassengerResponse;
import iga.pgligakordula.exception.ExistingReservationsException;
import iga.pgligakordula.exception.NotFoundException;
import iga.pgligakordula.model.Passenger;
import iga.pgligakordula.repository.PassengerRepository;
import iga.pgligakordula.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PassengerService {
    private final PassengerRepository passengerRepository;
    private final ReservationRepository reservationRepository;

    @Transactional(readOnly = true)
    public List<PassengerResponse> getAllPassengers() {
        return passengerRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PassengerResponse getPassengerById(Long id){
        return mapToResponseDTO(findPassengerById(id));
    }

    public PassengerResponse createPassenger(PassengerRequest passengerRequest) {
        Passenger passenger = Passenger.builder()
                .firstName(passengerRequest.firstName())
                .lastName(passengerRequest.lastName())
                .email(passengerRequest.email())
                .phoneNumber(passengerRequest.phoneNumber())
                .build();
        return mapToResponseDTO(passengerRepository.save(passenger));
    }

    public PassengerResponse updatePassenger(Long id, PassengerRequest passengerRequest) {
        Passenger passenger = findPassengerById(id);

        passenger.setFirstName(passengerRequest.firstName());
        passenger.setLastName(passengerRequest.lastName());
        passenger.setEmail(passengerRequest.email());
        passenger.setPhoneNumber(passengerRequest.phoneNumber());

        return mapToResponseDTO(passengerRepository.save(passenger));
    }

    public void deletePassenger(Long id) {
        Passenger passenger = findPassengerById(id);
        if (reservationRepository.existsByPassengerId(id)) {
            throw new ExistingReservationsException("Passenger has existing reservations and can't be deleted.");
        }
        passengerRepository.delete(passenger);
    }

    private PassengerResponse mapToResponseDTO(Passenger passenger) {
        return new PassengerResponse(
                passenger.getId(),
                passenger.getFirstName(),
                passenger.getLastName(),
                passenger.getEmail(),
                passenger.getPhoneNumber()
        );
    }

    private Passenger findPassengerById(Long id){
        return passengerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Passenger with id " + id + " not found."));
    }
}
