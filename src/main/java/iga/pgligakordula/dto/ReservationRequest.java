package iga.pgligakordula.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record ReservationRequest(
        @NotBlank
        @Pattern(
                regexp = "^[1-9]\\d*[A-Za-z]$",
                message = "Invalid seat number"
        )
        String seatNumber,
        @NotNull
        @Positive
        Long flightId,
        @NotNull
        @Positive
        Long passengerId
) {
}
