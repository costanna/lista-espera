# Bloqueo pesimista sobre el hueco

## Contexto

Dos peticiones a la vez sobre el mismo hueco (doble clic, o aceptar mientras la oferta caduca) pueden leer el mismo estado y actuar las dos.

## Decisión

Antes de cancelar, aceptar, rechazar o caducar se bloquea la fila del hueco con `PESSIMISTIC_WRITE`. La segunda petición espera y, cuando le toca, lee el estado ya cambiado.

## Alternativa

Una columna `@Version`: las dos avanzan y la segunda falla al guardar. No hay esperas, pero hay que tratar ese error. Para una clínica con poco tráfico la espera no se nota.

## Cómo se comprueba

`ConcurrenciaTest` falla si se quita el bloqueo.
