package com.fisio.listaespera.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fisio.listaespera.modelo.EstadoOferta;
import com.fisio.listaespera.modelo.Franja;
import com.fisio.listaespera.modelo.Hueco;
import com.fisio.listaespera.modelo.Oferta;
import com.fisio.listaespera.modelo.Paciente;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.repositorio.OfertaRepository;
import com.fisio.listaespera.repositorio.PacienteRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
class OfertaServiceTest {

    @Autowired
    private OfertaService servicio;

    @Autowired
    private OfertaRepository ofertas;

    @Autowired
    private HuecoRepository huecos;

    @Autowired
    private PacienteRepository pacientes;

    @BeforeEach
    void vaciar() {
        ofertas.deleteAll();
        huecos.deleteAll();
        pacientes.deleteAll();
    }

    // La cita es siempre mañana a las 10:00
    private LocalDateTime manana() {
        return Reloj.ahora().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    private Paciente paciente(String nombre, int diasEnLista, Franja franja) {
        Paciente paciente = new Paciente();
        paciente.setNombre(nombre);
        paciente.setDias(Set.of(manana().getDayOfWeek()));
        paciente.setFranjas(Set.of(franja));
        paciente.setFechaAlta(Reloj.ahora().minusDays(diasEnLista));
        return pacientes.save(paciente);
    }

    private Hueco citaOcupada(LocalDateTime inicio) {
        Paciente actual = new Paciente();
        actual.setNombre("Actual");
        actual.setEnEspera(false);
        pacientes.save(actual);

        Hueco hueco = new Hueco();
        hueco.setInicio(inicio);
        hueco.setPaciente(actual);
        return huecos.save(hueco);
    }

    private Oferta ofertaPendiente() {
        List<Oferta> pendientes = ofertas.findByEstado(EstadoOferta.PENDIENTE);
        assertEquals(1, pendientes.size());
        return pendientes.get(0);
    }

    @Test
    void seOfreceAlCompatibleMasAntiguo() {
        paciente("Nuevo", 1, Franja.MANANA);
        paciente("Antiguo", 5, Franja.MANANA);
        paciente("Solo tardes", 9, Franja.TARDE);
        Hueco hueco = citaOcupada(manana());

        servicio.cancelarCita(hueco.getId());

        assertEquals("Antiguo", ofertaPendiente().getPaciente().getNombre());
    }

    @Test
    void cadaPacienteTieneSoloUnaOfertaPendiente() {
        paciente("Antiguo", 5, Franja.MANANA);
        paciente("Nuevo", 1, Franja.MANANA);
        Hueco primero = citaOcupada(manana());
        Hueco segundo = citaOcupada(manana().plusHours(1));

        servicio.cancelarCita(primero.getId());
        servicio.cancelarCita(segundo.getId());

        List<Oferta> pendientes = ofertas.findByEstado(EstadoOferta.PENDIENTE);
        assertEquals(2, pendientes.size());
        Long primerPaciente = pendientes.get(0).getPaciente().getId();
        Long segundoPaciente = pendientes.get(1).getPaciente().getId();
        assertNotEquals(primerPaciente, segundoPaciente);
    }

    @Test
    void elPlazoNoPasaDeLaHoraDeLaCita() {
        LocalDateTime inicio = Reloj.ahora().plusHours(1).withNano(0);
        Paciente marta = paciente("Marta", 1, Franja.MANANA);
        marta.setDias(Set.of(inicio.getDayOfWeek()));
        marta.setFranjas(Set.of(Franja.MANANA, Franja.TARDE));
        pacientes.save(marta);
        Hueco hueco = citaOcupada(inicio);

        servicio.cancelarCita(hueco.getId());

        assertEquals(inicio, ofertaPendiente().getFechaLimite());
    }

    @Test
    void elPlazoEsDeDosHorasComoMucho() {
        paciente("Marta", 1, Franja.MANANA);
        Hueco hueco = citaOcupada(manana().plusDays(7));
        LocalDateTime antes = Reloj.ahora().plusHours(2).minusMinutes(1);

        servicio.cancelarCita(hueco.getId());

        LocalDateTime limite = ofertaPendiente().getFechaLimite();
        assertEquals(true, limite.isAfter(antes));
        assertEquals(true, limite.isBefore(antes.plusMinutes(2)));
    }

    @Test
    void alAceptarSeAsignaElHuecoYSaleDeLaLista() {
        Paciente marta = paciente("Marta", 1, Franja.MANANA);
        Hueco hueco = citaOcupada(manana());
        servicio.cancelarCita(hueco.getId());

        servicio.aceptar(ofertaPendiente().getId());

        Hueco guardado = huecos.findById(hueco.getId()).orElseThrow();
        assertEquals(marta.getId(), guardado.getPaciente().getId());
        assertEquals(false, pacientes.findById(marta.getId()).orElseThrow().isEnEspera());
    }

    @Test
    void noSeAceptaFueraDePlazo() {
        paciente("Marta", 1, Franja.MANANA);
        Hueco hueco = citaOcupada(manana());
        servicio.cancelarCita(hueco.getId());
        Oferta oferta = ofertaPendiente();
        oferta.setFechaLimite(Reloj.ahora().minusMinutes(1));
        ofertas.save(oferta);

        assertThrows(ResponseStatusException.class, () -> servicio.aceptar(oferta.getId()));
    }

    @Test
    void alRechazarPasaAlSiguienteYNoVuelveAlPrimero() {
        paciente("Primero", 5, Franja.MANANA);
        paciente("Segundo", 1, Franja.MANANA);
        Hueco hueco = citaOcupada(manana());
        servicio.cancelarCita(hueco.getId());

        servicio.rechazar(ofertaPendiente().getId());
        assertEquals("Segundo", ofertaPendiente().getPaciente().getNombre());

        servicio.rechazar(ofertaPendiente().getId());
        assertEquals(0, ofertas.findByEstado(EstadoOferta.PENDIENTE).size());
    }

    @Test
    void siNoRespondeATiempoCaducaYPasaAlSiguiente() {
        paciente("Primero", 5, Franja.MANANA);
        paciente("Segundo", 1, Franja.MANANA);
        Hueco hueco = citaOcupada(manana());
        servicio.cancelarCita(hueco.getId());
        Oferta primera = ofertaPendiente();
        primera.setFechaLimite(Reloj.ahora().minusMinutes(1));
        ofertas.save(primera);

        servicio.caducarVencidas();

        assertEquals(EstadoOferta.CADUCADA, ofertas.findById(primera.getId()).orElseThrow().getEstado());
        assertEquals("Segundo", ofertaPendiente().getPaciente().getNombre());
    }

    @Test
    void noSeCancelaUnHuecoLibre() {
        Hueco hueco = citaOcupada(manana());
        servicio.cancelarCita(hueco.getId());

        assertThrows(ResponseStatusException.class, () -> servicio.cancelarCita(hueco.getId()));
    }

    @Test
    void noSeCancelaUnaCitaPasada() {
        Hueco hueco = citaOcupada(Reloj.ahora().minusDays(1));

        assertThrows(ResponseStatusException.class, () -> servicio.cancelarCita(hueco.getId()));
    }
}
