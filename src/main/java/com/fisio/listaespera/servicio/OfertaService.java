package com.fisio.listaespera.servicio;

import com.fisio.listaespera.modelo.EstadoOferta;
import com.fisio.listaespera.modelo.Hueco;
import com.fisio.listaespera.modelo.Oferta;
import com.fisio.listaespera.modelo.Paciente;
import com.fisio.listaespera.repositorio.HuecoRepository;
import com.fisio.listaespera.repositorio.OfertaRepository;
import com.fisio.listaespera.repositorio.PacienteRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OfertaService {

    private static final int HORAS_PARA_RESPONDER = 2;

    private final HuecoRepository huecos;
    private final PacienteRepository pacientes;
    private final OfertaRepository ofertas;

    public OfertaService(HuecoRepository huecos, PacienteRepository pacientes, OfertaRepository ofertas) {
        this.huecos = huecos;
        this.pacientes = pacientes;
        this.ofertas = ofertas;
    }

    @Transactional
    public void cancelarCita(Long huecoId) {
        Hueco hueco = huecos.buscarParaModificar(huecoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (hueco.getPaciente() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El hueco ya está libre");
        }
        if (hueco.getInicio().isBefore(Reloj.ahora())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita ya ha pasado");
        }
        hueco.setPaciente(null);
        ofrecerAlSiguiente(hueco);
    }

    @Transactional
    public void aceptar(Long ofertaId) {
        Oferta oferta = bloquearYBuscar(ofertaId);
        comprobarQueSePuedeResponder(oferta);
        Paciente paciente = oferta.getPaciente();
        if (!paciente.isEnEspera()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El paciente ya tiene cita");
        }
        oferta.cambiarEstado(EstadoOferta.ACEPTADA);
        oferta.getHueco().setPaciente(paciente);
        paciente.setEnEspera(false);
    }

    @Transactional
    public void rechazar(Long ofertaId) {
        Oferta oferta = bloquearYBuscar(ofertaId);
        comprobarQueSePuedeResponder(oferta);
        oferta.cambiarEstado(EstadoOferta.RECHAZADA);
        ofrecerAlSiguiente(oferta.getHueco());
    }

    // Se llama al recibir peticiones: así no hace falta una tarea programada
    @Transactional
    public void caducarVencidas() {
        List<Long> vencidas = ofertas.buscarVencidas(Reloj.ahora());
        for (Long ofertaId : vencidas) {
            Oferta oferta = bloquearYBuscar(ofertaId);
            // Otra petición puede haberla cerrado mientras esperábamos el bloqueo
            if (oferta.getEstado() == EstadoOferta.PENDIENTE) {
                oferta.cambiarEstado(EstadoOferta.CADUCADA);
                ofrecerAlSiguiente(oferta.getHueco());
            }
        }
    }

    // La oferta se lee después de bloquear el hueco, para no decidir con datos antiguos
    private Oferta bloquearYBuscar(Long ofertaId) {
        Long huecoId = ofertas.buscarHuecoId(ofertaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        huecos.buscarParaModificar(huecoId);
        return ofertas.findById(ofertaId).orElseThrow();
    }

    private void comprobarQueSePuedeResponder(Oferta oferta) {
        boolean cerrada = oferta.getEstado() != EstadoOferta.PENDIENTE;
        boolean fueraDePlazo = oferta.getFechaLimite().isBefore(Reloj.ahora());
        if (cerrada || fueraDePlazo) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La oferta ya no está disponible");
        }
    }

    private void ofrecerAlSiguiente(Hueco hueco) {
        LocalDateTime ahora = Reloj.ahora();
        if (hueco.getInicio().isBefore(ahora)) {
            return;
        }

        List<Paciente> enEspera = pacientes.findByEnEsperaTrueOrderByFechaAlta();
        for (Paciente paciente : enEspera) {
            if (!puedeRecibirOferta(paciente, hueco)) {
                continue;
            }

            LocalDateTime fechaLimite = ahora.plusHours(HORAS_PARA_RESPONDER);
            if (fechaLimite.isAfter(hueco.getInicio())) {
                fechaLimite = hueco.getInicio();
            }
            Oferta oferta = new Oferta();
            oferta.setHueco(hueco);
            oferta.setPaciente(paciente);
            oferta.setFechaLimite(fechaLimite);
            ofertas.save(oferta);
            return;
        }
    }

    private boolean puedeRecibirOferta(Paciente paciente, Hueco hueco) {
        if (!hueco.leVieneBien(paciente)) {
            return false;
        }
        // Dos cancelaciones a la vez podrían dar dos ofertas al mismo paciente, y si las
        // acepta a la vez tendría dos citas. Para evitarlo habría que bloquear también al paciente.
        if (ofertas.existsByPacienteAndEstado(paciente, EstadoOferta.PENDIENTE)) {
            return false;
        }
        boolean yaSeLeOfrecio = ofertas.existsByHuecoAndPaciente(hueco, paciente);
        return !yaSeLeOfrecio;
    }
}
