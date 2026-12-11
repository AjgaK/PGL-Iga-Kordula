# Flight Reservation System

## Project Overview

A REST API for managing flights, passengers and flight reservations, developed as part of the PGL recruitment assignment.

The application provides CRUD operations for all three resources, validates seat availability, prevents duplicate seat reservations and sends email confirmations after successful bookings.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Application framework |
| Spring MVC | REST API |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL | Relational database |
| Jakarta Validation | Input validation |
| Spring Boot Mail | Email notifications |
| Mailpit | Local SMTP testing |
| Lombok | Boilerplate code reduction |
| JUnit | Unit testing |
| Mockito | Dependency mocking |
| Springdoc OpenAPI | API documentation |
| Maven | Build and dependency management |
| Docker Compose | Container orchestration |


## Database Model

The application uses three main entities: Flight, Passenger and Reservation.


```mermaid
erDiagram
    FLIGHT ||--o{ RESERVATION : contains
    PASSENGER ||--o{ RESERVATION : makes

    FLIGHT {
        Long id PK
        String departurePlace
        String arrivalPlace
        Integer durationMinutes
        LocalDateTime departureTime
        String flightNumber
        FlightType flightType
        Integer totalSeats
    }

    PASSENGER {
        Long id PK
        String firstName
        String lastName
        String email
        String phoneNumber
    }

    RESERVATION {
        Long id PK
        String reservationNumber UK
        String seatNumber
        Long flightId FK
        Long passengerId FK
    }
```

Each reservation is associated with exactly one flight and one passenger. A flight or passenger can be associated with multiple reservations.

A database-level unique constraint on the flight ID and seat number prevents duplicate seat reservations.

## Getting Started

### Prerequisites

- Docker
- Docker Compose
- Git

### Running the application

Clone the repository:

```bash
git clone <repository-url>
cd PGL-Iga-Kordula
```

Build and start all services:

```bash
docker compose up --build -d
```

The application is available at:

| Service | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI documentation | http://localhost:8080/v3/api-docs |
| Mailpit | http://localhost:8025 |

To stop the application:

```bash
docker compose down
```

Database data is preserved using a Docker volume.

## API Endpoints

### Passengers

| Method | Endpoint | Description |
|---|---|---|
| GET | /passengers | Retrieve all passengers |
| GET | /passengers/{id} | Retrieve a passenger |
| POST | /passengers | Create a passenger |
| PUT | /passengers/{id} | Update a passenger |
| DELETE | /passengers/{id} | Delete a passenger |

### Flights

| Method | Endpoint | Description |
|---|---|---|
| GET | /flights | Retrieve all flights |
| GET | /flights/{id} | Retrieve a flight |
| POST | /flights | Create a flight |
| PUT | /flights/{id} | Update a flight |
| DELETE | /flights/{id} | Delete a flight |

### Reservations

| Method | Endpoint | Description |
|---|---|---|
| GET | /reservations | Retrieve all reservations |
| GET | /reservations/{id} | Retrieve a reservation |
| POST | /reservations | Create a reservation |
| PUT | /reservations/{id} | Update a reservation |
| DELETE | /reservations/{id} | Cancel a reservation |

## Example Usage

### 1. Create a passenger

POST /passengers

```json
{
  "firstName": "Stefan",
  "lastName": "Batory",
  "email": "stefan.batory@gmail.com",
  "phoneNumber": "+48500000001"
}
```

### 2. Create a flight

POST /flights

```json
{
  "departurePlace": "WAW",
  "arrivalPlace": "BUD",
  "durationMinutes": 85,
  "departureTime": "2027-07-15T12:30:00",
  "flightNumber": "LO535",
  "flightType": "ONE_WAY",
  "totalSeats": 120
}
```

The departure time must be in the future.

### 3. Create a reservation

POST /reservations

```json
{
  "flightId": 1,
  "passengerId": 1,
  "seatNumber": "7B"
}
```

### 4. Verify the email confirmation

Open http://localhost:8025 to view the reservation confirmation email.

## Validation and business rules

The application implements the following validation rules:

- Mandatory fields cannot be empty.
- Email addresses and phone numbers must match supported formats.
- Flight duration and seat capacity must be positive.
- Departure and arrival locations must be different.
- Newly created flights must have a future departure time.
- Reservations cannot be created for flights that have already departed.
- Existing reservations cannot be modified after departure.
- A seat cannot be reserved more than once on the same flight.
- The number of reservations is checked against the flight capacity.
- Seat numbers are normalized before validation and persistence.

## Email Notifications

After a successful reservation, the application publishes a reservation creation event.

The event listener sends a confirmation email after the database transaction has been committed.

The confirmation includes:

- Passenger name
- Reservation number
- Flight number
- Departure date and time
- Selected seat

Mailpit is used as a local SMTP server, allowing email functionality to be demonstrated without configuring external email credentials.

Failed email sending attempts are logged without rolling back an already committed reservation.

## Testing

Unit tests are implemented using JUnit and Mockito.

The test suite covers:

- Passenger CRUD operations
- Flight CRUD operations
- Reservation CRUD operations
- Resource-not-found scenarios
- Flight validation
- Seat availability validation
- Flight capacity validation
- Seat number normalization
- Reservation updates
- Confirmation email generation
- Email event handling

## Author

Iga Kordula

Developed as a recruitment assignment for the PGL Development Team.