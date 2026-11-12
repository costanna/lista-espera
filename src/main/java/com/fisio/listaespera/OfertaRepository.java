package com.fisio.listaespera;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {

    List<Oferta> findByEstado(EstadoOferta estado);

    boolean existsByPacienteAndEstado(Paciente paciente, EstadoOferta estado);

    boolean existsByHuecoAndPaciente(Hueco hueco, Paciente paciente);
}
