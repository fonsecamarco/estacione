package com.estacione.repository;

import com.estacione.model.Permanencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermanenciaRepository extends JpaRepository<Permanencia, Long> {

    boolean existsByVeiculoIdAndSaidaIsNull(Long veiculoId);
}
