package com.fisio.listaespera.servicio;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class Reloj {

    // El servidor puede estar en otra zona horaria que la clínica
    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZoneId.of("Europe/Madrid"));
    }
}
