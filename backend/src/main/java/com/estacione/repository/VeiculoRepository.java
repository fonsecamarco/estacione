package com.estacione.repository;

import com.estacione.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {


    boolean existsByPlaca(String placa);

    boolean existsByClienteId(Long clienteId);

}
