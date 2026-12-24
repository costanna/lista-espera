package com.fisio.listaespera.controlador;

import com.fisio.listaespera.modelo.Franja;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.time.DayOfWeek;
import java.util.Set;

public record PacienteRequest(
        @NotBlank String nombre,
        @NotBlank String telefono,
        @NotEmpty Set<DayOfWeek> dias,
        @NotEmpty Set<Franja> franjas) {
}
