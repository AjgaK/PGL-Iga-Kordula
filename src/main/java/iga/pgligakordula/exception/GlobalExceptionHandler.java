package iga.pgligakordula.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(
            NotFoundException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalArgument(
            IllegalArgumentException exception) {
        return Map.of("message", exception.getMessage());
    }


    @ExceptionHandler(InvalidDepartureTimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidDepartureTime(
            InvalidDepartureTimeException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(SeatNotAvailableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleSeatNotAvailable(
            SeatNotAvailableException exception) {
        return Map.of("message", exception.getMessage());
    }

    @ExceptionHandler(ExistingReservationsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleExistingReservations(
            ExistingReservationsException exception) {
        return Map.of("message", exception.getMessage());
    }
}
