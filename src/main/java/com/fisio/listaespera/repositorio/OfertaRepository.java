package com.fisio.listaespera.repositorio;

import com.fisio.listaespera.modelo.EstadoOferta;
import com.fisio.listaespera.modelo.Hueco;
import com.fisio.listaespera.modelo.Oferta;
import com.fisio.listaespera.modelo.Paciente;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OfertaRepository extends JpaRepository<Oferta, Long> {

    List<Oferta> findByEstado(EstadoOferta estado);

    List<Oferta> findByEstadoNotOrderByIdDesc(EstadoOferta estado);

    @Query("select o.hueco.id from Oferta o where o.id = :id")
    Optional<Long> buscarHuecoId(Long id);

    // Ordenadas por hueco para que dos peticiones bloqueen en el mismo orden
    @Query("select o.id from Oferta o where o.estado = EstadoOferta.PENDIENTE "
            + "and o.fechaLimite < :ahora order by o.hueco.id")
    List<Long> buscarVencidas(LocalDateTime ahora);

    boolean existsByPacienteAndEstado(Paciente paciente, EstadoOferta estado);

    boolean existsByHuecoAndPaciente(Hueco hueco, Paciente paciente);
}
