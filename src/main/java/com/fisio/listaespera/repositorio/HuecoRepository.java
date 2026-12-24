package com.fisio.listaespera.repositorio;

import com.fisio.listaespera.modelo.Hueco;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface HuecoRepository extends JpaRepository<Hueco, Long> {

    List<Hueco> findAllByOrderByInicio();

    boolean existsByInicioAfter(LocalDateTime momento);

    // Bloquea la fila: otra petición sobre el mismo hueco espera a que termine esta
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from Hueco h where h.id = :id")
    Optional<Hueco> buscarParaModificar(Long id);
}
