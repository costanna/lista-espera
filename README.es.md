# Lista de espera de fisioterapia

[English](README.md)

Cuando alguien cancela una cita, la clínica ofrece el hueco al paciente que más tiempo lleva esperando y al que le viene bien ese día y esa franja. Las reglas completas están en [docs/spec.md](docs/spec.md).

Java 21, Spring Boot 4 y PostgreSQL. La pantalla es HTML, CSS y JavaScript sin librerías.

## Capturas

![Escritorio, modo claro](docs/capturas/escritorio.png)

<img src="docs/capturas/movil-oscuro.png" alt="Móvil, modo oscuro" width="300">

## Cómo funciona

1. Un paciente se apunta con los días y franjas que le vienen bien (mañana, antes de las 14:00, o tarde).
2. Al cancelarse una cita, se ofrece al paciente compatible que lleva más tiempo esperando.
3. Tiene 2 horas para responder, nunca más allá de la hora de la cita. Si rechaza o no responde, pasa al siguiente.
4. Un hueco nunca se asigna a dos personas.

## Arrancar

Hace falta Java 21 y Docker.

```
docker compose up -d
./mvnw spring-boot:run
```

Abre http://localhost:8085. Con `APP_DEMO=true`, si al arrancar no quedan citas futuras, se borra todo y se crean datos de ejemplo. Pulsa «Cancelar cita» y luego acepta o rechaza la oferta.

## Tests

```
./mvnw test
```

Usan la base de datos `listaespera_test` del mismo contenedor y la vacían en cada ejecución. GitHub Actions los lanza en cada push a `main`.

## Decisiones

- [Bloqueo pesimista sobre el hueco](docs/adr/0001-bloqueo-pesimista.md): dos peticiones sobre el mismo hueco no pueden actuar las dos. Sin el bloqueo, los tests de concurrencia fallan.
- [Caducidad sin tareas programadas](docs/adr/0002-caducidad-sin-tareas.md): las ofertas vencidas se cierran al llegar una petición, así el servidor y la base de datos pueden dormir.

## Límites conocidos

- No hay usuarios ni contraseñas: cualquiera puede aceptar una oferta o ver los teléfonos. No sirve para datos reales.
- Si dos huecos se cancelan exactamente a la vez, un paciente podría recibir dos ofertas, y si las acepta a la vez se quedaría con las dos citas.
- Si al cancelar no hay nadie compatible, el hueco queda libre aunque después se apunte alguien que encaje.

## Qué haría después

Avisar al paciente por correo o SMS, ofrecer los huecos libres a quien se apunta más tarde y añadir usuarios para la recepción.
