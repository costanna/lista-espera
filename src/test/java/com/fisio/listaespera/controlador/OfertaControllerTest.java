package com.fisio.listaespera.controlador;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.fisio.listaespera.modelo.EstadoOferta;
import com.fisio.listaespera.modelo.Oferta;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.repositorio.OfertaRepository;
import com.fisio.listaespera.repositorio.PacienteRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OfertaControllerTest {

    @Autowired
    private MockMvc mvc;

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

    @Test
    void elHistorialSoloTieneLasCerradasYLaUltimaVaPrimero() throws Exception {
        Oferta rechazada = new Oferta();
        rechazada.cambiarEstado(EstadoOferta.RECHAZADA);
        ofertas.save(rechazada);
        Oferta aceptada = new Oferta();
        aceptada.cambiarEstado(EstadoOferta.ACEPTADA);
        ofertas.save(aceptada);
        Oferta pendiente = new Oferta();
        pendiente.setFechaLimite(LocalDateTime.now().plusDays(1));
        ofertas.save(pendiente);

        mvc.perform(get("/api/ofertas/historial"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].estado").value("ACEPTADA"))
                .andExpect(jsonPath("$[1].estado").value("RECHAZADA"));
    }
}
