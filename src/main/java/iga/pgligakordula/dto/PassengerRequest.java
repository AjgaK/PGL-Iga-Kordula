package iga.pgligakordula.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PassengerRequest(
        @NotBlank
        String firstName,

        @NotBlank
        String lastName,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Pattern(
                regexp = "^\\+[1-9]\\d{1,14}$",
                message = "Invalid phone number"
        )
        String phoneNumber
) {
}
