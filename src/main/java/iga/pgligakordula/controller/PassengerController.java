package iga.pgligakordula.controller;

import iga.pgligakordula.dto.PassengerRequest;
import iga.pgligakordula.dto.PassengerResponse;
import iga.pgligakordula.service.PassengerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/passengers")
@RequiredArgsConstructor
@Tag(
        name = "Passengers",
        description = "Operations related to passengers"
)
public class PassengerController {
    private final PassengerService passengerService;

    @GetMapping
    @Operation(
            summary = "Get all passengers",
            description = "Retrieves a list of all registered passengers."
    )
    public List<PassengerResponse> getAllPassengers() {
        return passengerService.getAllPassengers();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get passenger by ID",
            description = "Retrieves passenger details based on the provided ID."
    )
    public PassengerResponse getPassengerById(@PathVariable Long id) {
        return passengerService.getPassengerById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a passenger",
            description = "Registers a new passenger."
    )
    public PassengerResponse createPassenger(@Valid @RequestBody PassengerRequest passengerRequest) {
        return passengerService.createPassenger(passengerRequest);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a passenger",
            description = "Updates the details of an existing passenger."
    )
    public PassengerResponse updatePassenger(@PathVariable Long id, @Valid @RequestBody PassengerRequest passengerRequest) {
        return passengerService.updatePassenger(id, passengerRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a passenger",
            description = "Removes an existing passenger based on the provided ID."
    )
    public void deletePassenger(@PathVariable Long id) {
        passengerService.deletePassenger(id);
    }
}
