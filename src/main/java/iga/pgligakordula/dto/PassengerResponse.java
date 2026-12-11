package iga.pgligakordula.dto;

public record PassengerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber
) {
}
