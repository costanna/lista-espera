# Caducidad sin tareas programadas

## Contexto

Una oferta sin respuesta tiene que pasar al siguiente paciente. Los planes gratuitos cobran el tiempo que el servidor y la base de datos están despiertos.

## Decisión

Las ofertas vencidas se caducan al recibir una petición de huecos u ofertas, o al actuar sobre ellos.

## Consecuencia

Si nadie usa la aplicación, la oferta siguiente no se crea hasta que alguien entra, y su plazo de 2 horas empieza entonces. Con avisos por correo haría falta una tarea programada.
