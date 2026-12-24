# Lista de espera de fisioterapia

Cuando alguien cancela una cita, la clínica ofrece el hueco al paciente que más tiempo lleva esperando y al que le viene bien ese día y esa franja. Las reglas completas están en [docs/spec.md](docs/spec.md).

Java 21, Spring Boot 4 y PostgreSQL.

## Arrancar

Hace falta Java 21 y Docker.

```
docker compose up -d
./mvnw spring-boot:run
```

Abre http://localhost:8085. Si no quedan citas futuras, al arrancar se borra todo y se crean datos de ejemplo: pulsa «Cancelar cita» y luego acepta o rechaza la oferta.

## Tests

```
./mvnw test
```

Usan la base de datos `listaespera_test` del mismo contenedor. Cada vez que se ejecutan la vacían.

## Decisiones

- [Bloqueo pesimista sobre el hueco](docs/adr/0001-bloqueo-pesimista.md)
- [Caducidad sin tareas programadas](docs/adr/0002-caducidad-sin-tareas.md)

## Límites conocidos

- No hay usuarios ni contraseñas: cualquiera puede aceptar una oferta o ver los teléfonos. No sirve para datos reales.
- Si dos huecos se cancelan exactamente a la vez, un paciente podría recibir dos ofertas, y si las acepta a la vez se quedaría con las dos citas.
- Si al cancelar no hay nadie compatible, el hueco queda libre aunque después se apunte alguien que encaje.

## Qué haría después

Avisar al paciente por correo o SMS, ofrecer los huecos libres a quien se apunta más tarde y añadir usuarios para la recepción.
