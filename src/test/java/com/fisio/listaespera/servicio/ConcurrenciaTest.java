package com.fisio.listaespera.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fisio.listaespera.modelo.Franja;
import com.fisio.listaespera.modelo.Hueco;
import com.fisio.listaespera.modelo.Paciente;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.repositorio.OfertaRepository;
import com.fisio.listaespera.repositorio.PacienteRepository;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ConcurrenciaTest {

    // Un solo intento puede pasar por casualidad, porque los hilos no siempre coinciden
    private static final int INTENTOS = 20;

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

    private Hueco citaOcupadaConUnoEnEspera() {
        LocalDateTime inicio = Reloj.ahora().plusDays(1);

        Paciente enEspera = new Paciente();
        enEspera.setDias(Set.of(inicio.getDayOfWeek()));
        enEspera.setFranjas(Set.of(Franja.MANANA, Franja.TARDE));
        enEspera.setFechaAlta(Reloj.ahora());
        pacientes.save(enEspera);

        Paciente actual = new Paciente();
        actual.setEnEspera(false);
        pacientes.save(actual);

        Hueco hueco = new Hueco();
        hueco.setInicio(inicio);
        hueco.setPaciente(actual);
        return huecos.save(hueco);
    }

    // Lanza la misma acción en dos hilos a la vez y cuenta cuántos la consiguen
    private int ejecutarDosALaVez(Runnable accion) throws InterruptedException {
        CountDownLatch salida = new CountDownLatch(1);
        AtomicInteger conseguidos = new AtomicInteger();
        Runnable tarea = () -> {
            try {
                salida.await();
                accion.run();
                conseguidos.incrementAndGet();
            } catch (Exception e) {
                // Que uno de los dos falle es lo esperado
            }
        };
        Thread primero = new Thread(tarea);
        Thread segundo = new Thread(tarea);
        primero.start();
        segundo.start();
        salida.countDown();
        primero.join();
        segundo.join();
        return conseguidos.get();
    }

    @Test
    void unaOfertaSoloSeAceptaUnaVez() throws InterruptedException {
        for (int i = 0; i < INTENTOS; i++) {
            vaciar();
            servicio.cancelarCita(citaOcupadaConUnoEnEspera().getId());
            Long ofertaId = ofertas.findAll().get(0).getId();

            assertEquals(1, ejecutarDosALaVez(() -> servicio.aceptar(ofertaId)));
        }
    }

    @Test
    void dosCancelacionesALaVezCreanUnaSolaOferta() throws InterruptedException {
        for (int i = 0; i < INTENTOS; i++) {
            vaciar();
            Long huecoId = citaOcupadaConUnoEnEspera().getId();

            assertEquals(1, ejecutarDosALaVez(() -> servicio.cancelarCita(huecoId)));
            assertEquals(1, ofertas.count());
        }
    }
}
