package iga.pgligakordula.controller;

import iga.pgligakordula.dto.FlightRequest;
import iga.pgligakordula.dto.FlightResponse;
import iga.pgligakordula.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/flights")
@RequiredArgsConstructor
@Tag(
        name = "Flights",
        description = "Operations related to flights"
)
public class FlightController {
    private final FlightService flightService;


    @GetMapping
    @Operation(
            summary = "Get all flights",
            description = "Retrieves a list of all registered flights."
    )
    public List<FlightResponse> getAllFlights() {
        return flightService.getAllFlights();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get flight by ID",
            description = "Retrieves flight details based on the provided ID."
    )
    public FlightResponse getFlightById(@PathVariable Long id) {
        return flightService.getFlightById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a flight",
            description = "Creates a new flight with different departure and arrival locations and a future departure time."
    )
    public FlightResponse createFlight(@Valid @RequestBody FlightRequest flightRequest) {
        return flightService.createFlight(flightRequest);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a flight",
            description = "Updates the details of an existing flight."
    )
    public FlightResponse updateFlight(@PathVariable Long id, @Valid @RequestBody FlightRequest flightRequest) {
        return flightService.updateFlight(id, flightRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a flight",
            description = "Removes an existing flight based on the provided ID."
    )
    public void deleteFlight(@PathVariable Long id) {
        flightService.deleteFlight(id);
    }
}
