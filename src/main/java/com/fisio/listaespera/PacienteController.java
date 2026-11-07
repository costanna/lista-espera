package com.fisio.listaespera;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private static final Logger log = LoggerFactory.getLogger(PacienteController.class);

    private final PacienteRepository pacientes;

    public PacienteController(PacienteRepository pacientes) {
        this.pacientes = pacientes;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Paciente apuntar(@Valid @RequestBody PacienteRequest datos) {
        try {
            Paciente paciente = new Paciente();
            paciente.setNombre(datos.nombre());
            paciente.setTelefono(datos.telefono());
            paciente.setDias(datos.dias());
            paciente.setFranjas(datos.franjas());
            paciente.setFechaAlta(Reloj.ahora());
            return pacientes.save(paciente);
        } catch (Exception e) {
            log.error("Error al apuntar un paciente", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
