package com.fisio.listaespera.servicio;

import com.fisio.listaespera.modelo.Franja;
import com.fisio.listaespera.modelo.Hueco;
import com.fisio.listaespera.modelo.Paciente;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.repositorio.OfertaRepository;
import com.fisio.listaespera.repositorio.PacienteRepository;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.demo", havingValue = "true")
public class DatosDemo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosDemo.class);

    private final PacienteRepository pacientes;
    private final HuecoRepository huecos;

    private final OfertaRepository ofertas;

    public DatosDemo(PacienteRepository pacientes, HuecoRepository huecos, OfertaRepository ofertas) {
        this.pacientes = pacientes;
        this.huecos = huecos;
        this.ofertas = ofertas;
    }

    @Override
    public void run(String... args) {
        try {
            if (huecos.existsByInicioAfter(Reloj.ahora())) {
                return;
            }
            // Sin citas futuras la demo no deja cancelar nada: se empieza de cero.
            // El orden importa: las ofertas apuntan a los huecos y estos a los pacientes
            ofertas.deleteAll();
            huecos.deleteAll();
            pacientes.deleteAll();
            crearEnEspera("Marta Ruiz", "600000001", 3);
            crearEnEspera("Luis Soler", "600000002", 2);
            crearEnEspera("Nuria Vidal", "600000003", 1);

            LocalDateTime manana = Reloj.ahora().plusDays(1).withMinute(0).withSecond(0).withNano(0);
            crearCita("Jordi Pons", manana.withHour(10));
            crearCita("Elena Mas", manana.withHour(17));
            crearCita("Pau Ferrer", manana.plusDays(1).withHour(12));
        } catch (Exception e) {
            log.error("No se han podido crear los datos de ejemplo", e);
        }
    }

    private void crearEnEspera(String nombre, String telefono, int diasEnLista) {
        Paciente paciente = new Paciente();
        paciente.setNombre(nombre);
        paciente.setTelefono(telefono);
        paciente.setDias(new HashSet<>(Set.of(DayOfWeek.values())));
        paciente.setFranjas(new HashSet<>(Set.of(Franja.values())));
        paciente.setFechaAlta(Reloj.ahora().minusDays(diasEnLista));
        pacientes.save(paciente);
    }

    private void crearCita(String nombre, LocalDateTime inicio) {
        Paciente paciente = new Paciente();
        paciente.setNombre(nombre);
        paciente.setEnEspera(false);
        pacientes.save(paciente);

        Hueco hueco = new Hueco();
        hueco.setInicio(inicio);
        hueco.setPaciente(paciente);
        huecos.save(hueco);
    }
}
