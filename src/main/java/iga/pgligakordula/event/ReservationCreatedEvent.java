package iga.pgligakordula.event;

import iga.pgligakordula.dto.ReservationResponse;

public record ReservationCreatedEvent (ReservationResponse reservation) {
}
