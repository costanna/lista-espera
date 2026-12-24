package com.fisio.listaespera.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fisio.listaespera.modelo.Hueco;
import com.fisio.listaespera.modelo.Oferta;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.repositorio.OfertaRepository;
import com.fisio.listaespera.repositorio.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DatosDemoTest {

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

    private void crearDatosDemo() {
        new DatosDemo(pacientes, huecos, ofertas).run();
    }

    private Hueco huecoCon(int dias) {
        Hueco hueco = new Hueco();
        hueco.setInicio(Reloj.ahora().plusDays(dias));
        return huecos.save(hueco);
    }

    @Test
    void siTodasLasCitasHanPasadoSeEmpiezaDeCero() {
        Oferta oferta = new Oferta();
        oferta.setHueco(huecoCon(-1));
        ofertas.save(oferta);

        crearDatosDemo();

        assertEquals(3, huecos.count());
        assertEquals(0, ofertas.count());
        assertEquals(6, pacientes.count());
    }

    @Test
    void siQuedaUnaCitaFuturaNoSeBorraNada() {
        huecoCon(1);

        crearDatosDemo();

        assertEquals(1, huecos.count());
        assertEquals(0, pacientes.count());
    }
}
