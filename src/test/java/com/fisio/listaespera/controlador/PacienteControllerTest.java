package com.fisio.listaespera.controlador;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fisio.listaespera.modelo.Paciente;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.repositorio.OfertaRepository;
import com.fisio.listaespera.repositorio.PacienteRepository;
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

    @Test
    void laListaNoIncluyeAQuienYaTieneCita() throws Exception {
        Paciente esperando = new Paciente();
        esperando.setNombre("Luis");
        pacientes.save(esperando);
        Paciente atendido = new Paciente();
        atendido.setNombre("Ana");
        atendido.setEnEspera(false);
        pacientes.save(atendido);

        mvc.perform(get("/api/pacientes"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Luis"));
    }
}
