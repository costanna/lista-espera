package com.fisio.listaespera;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {

    List<Oferta> findByEstado(EstadoOferta estado);

    @Query("select o.hueco.id from Oferta o where o.id = :id")
    Optional<Long> buscarHuecoId(Long id);

    boolean existsByPacienteAndEstado(Paciente paciente, EstadoOferta estado);

    boolean existsByHuecoAndPaciente(Hueco hueco, Paciente paciente);
}
