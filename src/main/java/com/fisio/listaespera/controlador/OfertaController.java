package com.fisio.listaespera.controlador;

import com.fisio.listaespera.modelo.EstadoOferta;
import com.fisio.listaespera.modelo.Oferta;
import com.fisio.listaespera.repositorio.OfertaRepository;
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
@RequestMapping("/api/ofertas")
public class OfertaController {

    private static final Logger log = LoggerFactory.getLogger(OfertaController.class);

    private final OfertaRepository ofertas;
    private final OfertaService servicio;

    public OfertaController(OfertaRepository ofertas, OfertaService servicio) {
        this.ofertas = ofertas;
        this.servicio = servicio;
    }

    @GetMapping
    public List<Oferta> pendientes() {
        try {
            servicio.caducarVencidas();
            return ofertas.findByEstado(EstadoOferta.PENDIENTE);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al listar", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/historial")
    public List<Oferta> historial() {
        try {
            servicio.caducarVencidas();
            return ofertas.findByEstadoNotOrderByIdDesc(EstadoOferta.PENDIENTE);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al listar el historial", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{id}/aceptar")
    public void aceptar(@PathVariable Long id) {
        try {
            servicio.caducarVencidas();
            servicio.aceptar(id);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al aceptar una oferta", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{id}/rechazar")
    public void rechazar(@PathVariable Long id) {
        try {
            servicio.caducarVencidas();
            servicio.rechazar(id);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al rechazar una oferta", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
