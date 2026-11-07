package com.fisio.listaespera;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PacienteControllerTest {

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
    void seApuntaConDiasYFranjas() throws Exception {
        String json = """
                {"nombre": "Marta", "telefono": "600000001", "dias": ["MONDAY"], "franjas": ["TARDE"]}
                """;

        mvc.perform(post("/api/pacientes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void sinDiasNoSePuedeApuntar() throws Exception {
        String json = """
                {"nombre": "Marta", "telefono": "600000001", "dias": [], "franjas": ["TARDE"]}
                """;

        mvc.perform(post("/api/pacientes").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }
}
