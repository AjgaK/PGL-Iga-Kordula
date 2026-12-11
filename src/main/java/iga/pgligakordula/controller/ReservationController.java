package iga.pgligakordula.controller;

import iga.pgligakordula.dto.ReservationRequest;
import iga.pgligakordula.dto.ReservationResponse;
import iga.pgligakordula.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(
        name = "Reservations",
        description = "Operations related to flight reservations"
)
public class ReservationController {
    private final ReservationService reservationService;

    @GetMapping
    @Operation(
            summary = "Get all reservations",
            description = "Retrieves all reservations, including flight details, "
                    + "passenger information and departure status."
    )
    public List<ReservationResponse> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get reservation by ID",
            description = "Retrieves detailed information about a specific reservation."
    )
    public ReservationResponse getReservationById(@PathVariable Long id) {
        return reservationService.getReservationById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a reservation",
            description = "Creates a reservation after validating flight departure time, "
                    + "seat availability and flight capacity. Generates a unique "
                    + "reservation number and sends a confirmation email after "
                    + "successful database commit."
    )
    public ReservationResponse createReservation(@Valid @RequestBody ReservationRequest reservationRequest) {
        return reservationService.createReservation(reservationRequest);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a reservation",
            description = "Updates the flight, passenger or selected seat of an "
                    + "existing reservation. Validates departure times, seat "
                    + "availability and flight capacity before applying changes."
    )
    public ReservationResponse updateReservation(@PathVariable Long id, @Valid @RequestBody ReservationRequest reservationRequest) {
        return reservationService.updateReservation(id, reservationRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Cancel a reservation",
            description = "Removes an existing reservation and releases the previously reserved seat."
    )
    public void deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
    }
}
