<!-- flows:start -->
# Cinema seat bookings

Customers reserve a numbered seat and retrieve the confirmation by reference.
Follow the left column to book or the right column to look up a booking.
Solid arrows show calls; dashed arrows show results or errors.

```mermaid
---
config:
  theme: base
  themeVariables:
    darkMode: true
    background: "#1a1b26"
    clusterBkg: "#1e2030"
    clusterBorder: "#545c7e"
    titleColor: "#c8d3f5"
    textColor: "#c8d3f5"
    lineColor: "#9099b2"
    edgeLabelBackground: "#1a1b26"
---
flowchart TB
    subgraph input["Input adapter · SeatBookingController"]
        post["<b>POST /v1/bookings</b><br/>Reserve a seat<br/>201 Created · 400 Bad Request"]
        get["<b>GET /v1/bookings/{reference}</b><br/>Retrieve a confirmation<br/>200 OK · 404 Not Found"]
    end
    subgraph logic["Business logic · SeatBookingService"]
        create["<b>create · Write transaction</b><br/>Generate reference and parse coordinates<br/>Map saved booking to confirmation"]
        find["<b>find · Read-only transaction</b><br/>Search by reference prefix<br/>Map match to confirmation if present"]
    end
    subgraph output["Output adapter · SeatBookingRepository"]
        save["<b>save</b><br/>Persist new SeatBooking"]
        lookup["<b>findFirstByReferenceStartingWith</b><br/>Fetch at most one booking"]
    end
    subgraph storage["Shared database · MySQL 8.4 · seat_booking"]
        insert["<b>INSERT</b><br/>Unique reference<br/>Unique row and seat across all shows"]
        select["<b>SELECT</b><br/>Reference starts with prefix<br/>No explicit ordering"]
    end

    post -->|CreateRequest| create
    create -->|SeatBooking| save
    save --> insert
    insert -.->|Row or constraint error| save
    save -.->|Booking or error| create
    create -.->|Confirmation or error| post

    get -->|Reference| find
    find -->|Prefix| lookup
    lookup --> select
    select -.->|Zero or one row| lookup
    lookup -.->|Booking or empty| find
    find -.->|Confirmation or empty| get

    classDef write fill:#222436,stroke:#82aaff,stroke-width:2px,color:#82aaff
    classDef read fill:#222436,stroke:#ff966c,stroke-width:2px,color:#ff966c
    class post,create,save,insert write
    class get,find,lookup,select read
```

## Reserve a seat — `POST /v1/bookings`

The customer sends a JSON [CreateRequest](src/main/java/com/fszuberski/cinema/controller/dto/CreateRequest.java):

```json
{"name":"Ada","showCode":"noon","seatRow":"03","seatNumber":"8"}
```

[SeatBookingController.create](src/main/java/com/fszuberski/cinema/controller/SeatBookingController.java)
binds the body without `@Valid`, so the `@NotBlank` annotation on `name` does
not reject blank names here. In a write transaction,
[SeatBookingService.create](src/main/java/com/fszuberski/cinema/service/SeatBookingService.java)
generates a UUID without hyphens and parses both coordinates with `Integer.parseInt`.
`"03"` and `"3"` identify the same row. The service checks no auditorium bounds.

The service calls [SeatBookingRepository.save](src/main/java/com/fszuberski/cinema/repository/SeatBookingRepository.java)
without checking availability first. [MySQL 8.4](src/main/resources/application.properties)
stores the [SeatBooking](src/main/java/com/fszuberski/cinema/repository/SeatBooking.java).
[V1](src/main/resources/db/migration/V1__create_seat_booking.sql) requires a unique
reference and non-null `name` and `show_code` columns of up to 50 characters each.
It generates the ID and creation timestamp.
[V2](src/main/resources/db/migration/V2__protect_allocation.sql) makes
`(seat_row, seat_number)` unique. **Booking row 3, seat 8 at noon also blocks
that seat for the evening** because `uq_allocation` omits `show_code`.

- **201 Created:** `SeatBookingService.confirmation` converts the saved coordinates
  back to strings. After commit, the controller returns a
  [Confirmation](src/main/java/com/fszuberski/cinema/controller/dto/Confirmation.java), for example:
  ```json
  {"reference":"c83ed63984f14a46aab658752527bdf7","name":"Ada","showCode":"noon","seatRow":"3","seatNumber":"8"}
  ```
- **400 Bad Request:** `SeatBookingController.invalidRequest` returns
  `{"message":"Invalid booking"}` for `NumberFormatException` (including missing
  or malformed coordinates) or `DataIntegrityViolationException` (including a
  duplicate seat). The failed transaction leaves no new booking.

## Retrieve a confirmation — `GET /v1/bookings/{reference}`

The customer supplies the reference from POST.
[SeatBookingController.find](src/main/java/com/fszuberski/cinema/controller/SeatBookingController.java)
passes the path value to [SeatBookingService.find](src/main/java/com/fszuberski/cinema/service/SeatBookingService.java)
in a read-only transaction. The service calls
[SeatBookingRepository.findFirstByReferenceStartingWith](src/main/java/com/fszuberski/cinema/repository/SeatBookingRepository.java).

- **200 OK:** The service maps the first match to the same confirmation as POST.
  Even `GET /v1/bookings/c83ed639` can return the example above. If several
  references share that prefix, the query specifies no order to choose among them.
- **404 Not Found:** An empty repository result stays empty through the service.
  The controller throws `ResponseStatusException` with `NOT_FOUND`.

## Evidence and scope

This guide describes source inspection, not a live run.
[SeatBookingServiceTest](src/test/java/com/fszuberski/cinema/service/SeatBookingServiceTest.java)
mocks the save. [SeatBookingControllerIT](src/test/java/com/fszuberski/cinema/controller/SeatBookingControllerIT.java)
checks the committed row and timestamp using an exact `findByReference` read;
it does not exercise GET. [InterviewTest](src/test/java/com/fszuberski/cinema/InterviewTest.java)
expects separate allocations per screening and a `409` for an occupied seat.
Those are pending requirements in the separate
[`interviewTest` task](../gradle/boot-drill.gradle.kts).
<!-- flows:end -->
