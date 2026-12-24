# Physiotherapy waiting list

[Español](README.es.md)

When someone cancels an appointment, the clinic offers the slot to the patient who has been waiting longest and can make that day and time. The full rules are in [docs/spec.md](docs/spec.md) (in Spanish, like the code and the screen).

Java 21, Spring Boot 4 and PostgreSQL. The screen is plain HTML, CSS and JavaScript.

## Screenshots

![Desktop, light mode](docs/capturas/escritorio.png)

<img src="docs/capturas/movil-oscuro.png" alt="Mobile, dark mode" width="300">

## How it works

1. A patient joins the list with the days and times that suit them (morning, before 14:00, or afternoon).
2. When an appointment is cancelled, the longest-waiting patient who fits gets an offer.
3. They have 2 hours to answer, never past the appointment time. If they decline or don't answer, the offer goes to the next patient.
4. A slot is never given to two people.

## Running it

You need Java 21 and Docker.

```
docker compose up -d
./mvnw spring-boot:run
```

Open http://localhost:8085. With `APP_DEMO=true`, if there are no future appointments at startup, everything is deleted and sample data is created. Press «Cancelar cita» (cancel appointment), then accept or decline the offer.

## Tests

```
./mvnw test
```

They use the `listaespera_test` database in the same container and empty it on every run. GitHub Actions runs them on each push to `main`.

## Decisions

Both are written in Spanish.

- [Pessimistic lock on the slot](docs/adr/0001-bloqueo-pesimista.md): two requests for the same slot can't both act. The concurrency tests fail without the lock.
- [Expiry without scheduled jobs](docs/adr/0002-caducidad-sin-tareas.md): expired offers are closed when a request comes in, so the server and database can sleep.

## Known limits

- There are no users or passwords: anyone can accept an offer or see phone numbers. It isn't fit for real data.
- If two slots are cancelled at exactly the same moment, a patient could get two offers, and by accepting both at once would keep both appointments.
- If nobody fits when an appointment is cancelled, the slot stays free even if a suitable patient joins later.

## What I would do next

Notify patients by email or SMS, offer free slots to people who join later and add accounts for the front desk.
