package com.fisio.listaespera;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HuecoRepository extends JpaRepository<Hueco, Long> {

    List<Hueco> findAllByOrderByInicio();
}
