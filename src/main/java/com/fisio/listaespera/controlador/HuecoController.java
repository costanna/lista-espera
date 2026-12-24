package com.fisio.listaespera.controlador;

import com.fisio.listaespera.modelo.Hueco;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.servicio.OfertaService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/huecos")
public class HuecoController {

    private static final Logger log = LoggerFactory.getLogger(HuecoController.class);

    private final HuecoRepository huecos;
    private final OfertaService servicio;

    public HuecoController(HuecoRepository huecos, OfertaService servicio) {
        this.huecos = huecos;
        this.servicio = servicio;
    }

    @GetMapping
    public List<Hueco> todos() {
        try {
            servicio.caducarVencidas();
            return huecos.findAllByOrderByInicio();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al listar", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{id}/cancelar")
    public void cancelar(@PathVariable Long id) {
        try {
            servicio.caducarVencidas();
            servicio.cancelarCita(id);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al cancelar una cita", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
