package com.fisio.listaespera.repositorio;

import com.fisio.listaespera.modelo.Paciente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    List<Paciente> findByEnEsperaTrueOrderByFechaAlta();
}
